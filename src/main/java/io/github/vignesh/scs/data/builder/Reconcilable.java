package io.github.vignesh.scs.data.builder;

public interface Reconcilable {

    boolean isReconciliationStateActive();
    void activeReconciliation();
    void deactivateReconciliation();

}
