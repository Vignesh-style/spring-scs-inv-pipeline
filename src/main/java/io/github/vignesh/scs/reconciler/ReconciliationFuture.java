package io.github.vignesh.scs.reconciler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class ReconciliationFuture extends DAGNode {

    private final AtomicInteger pendingFutures = new AtomicInteger(0);
    private final List<String> children = new ArrayList<>();
    private volatile CompletableFuture<Boolean> future;
    private ReconciliationTask ReconciliationTask;

    //pending futures count is responsible for future invocation, cause when it becomes 0 the Future of the spec
    //will in ACT. This specification control will maintain upon this.GlobalReconSpecMap.

    public ReconciliationFuture(String spec) {
        super(spec);
    }

    public AtomicInteger getPendingFutures() { return pendingFutures; }
    public List<String> getChildren() { return children; }
    public CompletableFuture<Boolean> getFuture() { return future; }
    public void setFuture(CompletableFuture<Boolean> future) { this.future = future; }


    public ReconciliationTask getReconciliationTask() {
        return ReconciliationTask;
    }

    public void setReconciliationTask(ReconciliationTask reconciliationTask) {
        ReconciliationTask = reconciliationTask;
    }

}


