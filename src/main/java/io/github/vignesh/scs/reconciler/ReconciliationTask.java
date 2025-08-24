package io.github.vignesh.scs.reconciler;

@FunctionalInterface
public interface ReconciliationTask {
    boolean execute(String spec) throws Exception;
}
