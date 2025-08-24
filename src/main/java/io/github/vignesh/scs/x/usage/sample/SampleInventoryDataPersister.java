package io.github.vignesh.scs.x.usage.sample;

import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.data.persister.DataPersister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

//@Component("SampleInventoryDataPersister")
public class SampleInventoryDataPersister extends DataPersister
{

    private static final Logger logger = LogManager.getLogger();

    @Override
    public DataPersisterResult doWorkFlowAdd(List<DataBuilderResult> userObject)
    {
        //scs-users-db.service.addToDB();
        return new DataPersisterResult(new ArrayList<>(), new ArrayList<>(), null);
    }

    @Override
    public DataPersisterResult doWorkFlowUpdate(List<DataBuilderResult> userObject) {
        //db-update logic.
        return new DataPersisterResult(new ArrayList<>(), new ArrayList<>(), null);
    }

    @Override
    public DataPersisterResult doWorkFlowDelete(List<DataBuilderResult> userObject)
    {
        //db-delete logic
        return new DataPersisterResult(new ArrayList<>(), new ArrayList<>(), null);
    }

    @Override
    protected void updateState(List<PersisterData> dataList) {
        //summarization logic.
    }
}