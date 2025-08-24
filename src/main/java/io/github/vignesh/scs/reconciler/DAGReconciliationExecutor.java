package io.github.vignesh.scs.reconciler;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Service
public class DAGReconciliationExecutor {

    private ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private static final Logger log = LogManager.getLogger(DAGReconciliationExecutor.class);
    private final Map<String, ReconciliationFuture> globalMap = new ConcurrentHashMap<>();
    private final Object executorLock = new Object();
    private ScheduledFuture<?> scheduledStart;


    public void submitSpec(String spec, List<String> dependencies, ReconciliationTask task) {

        ReconciliationFuture current = globalMap.computeIfAbsent(spec, ReconciliationFuture::new);
        current.setReconciliationTask(task);

        for (String parent : dependencies) {
            ReconciliationFuture parentNode = globalMap.computeIfAbsent(parent, ReconciliationFuture::new);
            parentNode.getChildren().add(spec);
            current.getPendingFutures().incrementAndGet();
        }

        scheduleStartExecution();
    }

    private void scheduleStartExecution() {

        if (scheduledStart != null && !scheduledStart.isDone()) {
            scheduledStart.cancel(false); // reset timer if more specs are coming
        }

        scheduledStart = scheduler.schedule(() -> {
            log.info("Debounced DAG startExecution triggered.");
            startExecution();
        }, 10, TimeUnit.SECONDS);  // wait 10 second before starting
    }

    private void startExecution() {

        ensureExecutorActive();

        List<String> ready = globalMap.values().stream()
            .filter(rf -> rf.getPendingFutures().get() == 0 && rf.getFuture() == null)
            .map(ReconciliationFuture::getSpec)
            .toList();

        ready.forEach(this::runSpec);

    }

    private void runSpec(String spec) {

        ReconciliationFuture rf = globalMap.get(spec);
        if (rf == null || rf.getFuture() != null) return;

        CompletableFuture<Boolean> future = CompletableFuture.supplyAsync(() -> runReconciliation(rf), executor)
            .thenApply(success -> {
                onTaskCompletion(spec, success);
                return success;
            });

        rf.setFuture(future);
    }

    private void onTaskCompletion(String completedSpec, boolean success) {
        ReconciliationFuture parent = globalMap.get(completedSpec);

        if (parent == null) return;

        if (!success) {
            log.warn("Spec {} failed. Dropping its children.", completedSpec);
            for (String child : parent.getChildren()) {
                globalMap.remove(child);
            }
            globalMap.remove(completedSpec);
            checkTermination();
            return;
        }

        for (String childSpec : parent.getChildren()) {
            ReconciliationFuture child = globalMap.get(childSpec);
            if (child == null) continue;

            int remaining = child.getPendingFutures().decrementAndGet();
            if (remaining == 0) {
                runSpec(childSpec);
            }
        }

        globalMap.remove(completedSpec);
        checkTermination();
    }

    private void checkTermination() {
        if (globalMap.isEmpty()) {
            executor.shutdown();
            log.info("All reconciliations completed. DAG execution ended.");
        }
    }

    private boolean runReconciliation(ReconciliationFuture rf) {
        try {
            log.info("Running reconciliation for spec: {}", rf.getSpec());
            return rf.getReconciliationTask().execute(rf.getSpec());
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void ensureExecutorActive() {
        if (executor.isShutdown() || executor.isTerminated()) {
            synchronized (executorLock) {
                if (executor.isShutdown() || executor.isTerminated()) {
                    log.info("Recreating executor as it was shutdown/terminated.");
                    // NOTE: Assign a new instance to `executor`
                    this.executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
                }
            }
        }
    }
}
