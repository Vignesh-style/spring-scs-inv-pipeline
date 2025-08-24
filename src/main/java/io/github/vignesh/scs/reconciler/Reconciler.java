package io.github.vignesh.scs.reconciler;

public interface Reconciler {

    ReconResult doRecon(ReconInput reconInput);
//    void reconEventsSubmitted(String objectType, DataBuilderMaster invDataBuilderMaster);
//    void persistenceCompleted(String objectType, DataBuilderMaster invDataBuilderMaster);

}
