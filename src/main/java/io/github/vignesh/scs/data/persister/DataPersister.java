package io.github.vignesh.scs.data.persister;

import io.github.vignesh.scs.commons.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public abstract class DataPersister {

    abstract protected DataPersisterResult doWorkFlowAdd(List<DataBuilderResult> userObject);

    abstract protected DataPersisterResult doWorkFlowUpdate(List<DataBuilderResult> userObject);

    abstract protected DataPersisterResult doWorkFlowDelete(List<DataBuilderResult> userObject);

    abstract protected void updateState(List<PersisterData> dataList);
}
