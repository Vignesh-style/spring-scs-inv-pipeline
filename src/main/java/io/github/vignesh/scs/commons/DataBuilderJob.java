package io.github.vignesh.scs.commons;

import io.github.vignesh.scs.data.builder.DataBuilder;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cloud.stream.function.StreamBridge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

public class DataBuilderJob implements Callable<DataBuilderResult>
{
    private static final Logger logger = LogManager.getLogger(DataBuilderJob.class);

    final OperationType OperationType;
    final DataBuilderConfig builderConfig;
    final DataBuilder dataBuilder;
    final NameIDType nit;
    final Object discoveredEvent;
    final Object persistedObject;
    final boolean isReconEvent;
    StreamBridge streamBridge;


    public DataBuilderJob(OperationType OperationType, NameIDType invBuilderDetail, Object discoveredEvent, Object persistedObject, DataBuilder dataBuilder, DataBuilderConfig builderConfig, boolean isReconEvent, StreamBridge streamBridge)
    {
        this.OperationType = OperationType;
        this.nit = invBuilderDetail;
        this.discoveredEvent = discoveredEvent;
        this.persistedObject = persistedObject;
        this.dataBuilder = dataBuilder;
        this.isReconEvent = isReconEvent;
        this.builderConfig = builderConfig;
        this.streamBridge = streamBridge;
    }

    @Override
    public DataBuilderResult call()
    {
        DataBuilderResult buildData = null;
        long start = System.currentTimeMillis();

        try
        {
            switch(OperationType)
            {
                case ADD :
                    buildData = dataBuilder.getDataflowAdd(nit, discoveredEvent, isReconEvent);
                    break;
                case UPDATE :
                    buildData = dataBuilder.getDataflowUpdate(nit, discoveredEvent, persistedObject, isReconEvent);
                    break;
                case DELETE :
                    buildData = dataBuilder.getDataflowDelete(nit, discoveredEvent, isReconEvent);
                    break;
                default:
                    break;
            }

            List<PersisterData> persistData = new ArrayList<>();

            if(buildData == null)
            {
                logger.info("Received BuildData is null..Updating builder failed status:{}, Op:{}", nit, OperationType);
                persistData = Collections.singletonList(new PersisterData(new EventInput(nit, discoveredEvent), new OperationTypeAndStatus(OperationType, Status.BUILDER_FAILED), "Builder failed with build data null"));
            }

            if(buildData != null && !buildData.isSuccess() && buildData.getTypeAndStatus().getStatus() == Status.BUILDER_FAILED)
            {
                logger.info("Received BuildData is not-null..Updating builder failed status:{}, Op:{}", nit, OperationType);
                persistData = Collections.singletonList(new PersisterData(new EventInput(nit, discoveredEvent), buildData.getTypeAndStatus(), buildData.getErrorReason()));
            }

            DataPersisterStreamObject builderDownStream = new DataPersisterStreamObject(persistData, builderConfig);
            streamBridge.send("builder-out-0", builderDownStream);

        }
        catch (Throwable e)
        {
            logger.error("Exception caught");
            logger.error("Exception occurred while forming  DataBuilder Job...- {}", nit, e);

            String errorReason = "BUILDER JOB FAILED" + e.getMessage();
            buildData = new DataBuilderResult(nit, new OperationTypeAndStatus(OperationType, Status.BUILDER_FAILED), discoveredEvent, false, errorReason);
        }

        long end = System.currentTimeMillis();
        logger.debug("Time taken to build addition  data for {} = {} ms", nit.getName(), end - start);
        return buildData;
    }
}