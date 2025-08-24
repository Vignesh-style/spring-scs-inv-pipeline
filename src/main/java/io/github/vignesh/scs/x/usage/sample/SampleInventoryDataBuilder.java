package io.github.vignesh.scs.x.usage.sample;

import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.data.builder.DataBuilder;
import io.github.vignesh.scs.data.builder.Reconcilable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

//@Component("SampleInventoryDataBuilder")
public class SampleInventoryDataBuilder implements DataBuilder, Reconcilable
{
    private static final Logger logger = LogManager.getLogger();

    private static String RECONCILIATION_STATE = "Non-Active";


    @Override
    public boolean isReconciliationStateActive() {
        return RECONCILIATION_STATE.equals("Active");
    }

    @Override
    public void activeReconciliation() {
        RECONCILIATION_STATE = "Active";
    }

    @Override
    public void deactivateReconciliation() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        RECONCILIATION_STATE = "Non-Active";
    }

    @Override
    public DataBuilderResult getDataflowAdd(NameIDType nit, Object userObject, boolean isReconEvent)
    {
        return new DataBuilderResult(nit, new OperationTypeAndStatus(OperationType.ADD, Status.COMPLETED), nit, true, null);
    }

    @Override
    public boolean isValidEvent(NameIDType nit, Object userObject)
    {
        return true;
    }

    @Override
    public DataBuilderResult getDataflowUpdate(NameIDType nit, Object discoveredUserObject, Object persistedUserObject, boolean isReconEvent) {
        return new DataBuilderResult(nit, new OperationTypeAndStatus(OperationType.UPDATE, Status.COMPLETED), nit, true, null);
    }

    @Override
    public DataBuilderResult getDataflowDelete(NameIDType nit, Object userObject, boolean isReconEvent)
    {
        return new DataBuilderResult(nit, new OperationTypeAndStatus(OperationType.DELETE, Status.COMPLETED), nit, true, null);
    }

}