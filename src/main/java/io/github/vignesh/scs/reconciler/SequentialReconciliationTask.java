package io.github.vignesh.scs.reconciler;

import io.github.vignesh.scs.config.BuilderConfig;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.config.entities.ObjectTypeNdSize;
import io.github.vignesh.scs.config.entities.ReconcilerConfig;
import io.github.vignesh.scs.data.builder.Reconcilable;
import io.github.vignesh.scs.commons.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationContext;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SequentialReconciliationTask implements ReconciliationTask {

    @Autowired
    BuilderConfig BuilderConfig;

    @Autowired
    ApplicationContext springContext;


    private static final Logger log = LogManager.getLogger(SequentialReconciliationTask.class);

    private final StreamBridge streamBridge;

    public SequentialReconciliationTask(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @Override
    public boolean execute(String spec) throws Exception {
        log.info("Running SequentialReconciliationTask for spec: {}", spec);
        return runReconciliation(spec);
    }

    public boolean runReconciliation(String spec) {

        DataBuilderConfig builderConfig = BuilderConfig.getBuilderConfigurations().get(spec);
        Reconcilable builder = springContext.getBean(builderConfig.getBuilderBeanName(), Reconcilable.class);

        try {

            List<ReconcilerConfig> reconcilers = BuilderConfig.getBuilderToReconcilerConf().get(spec);

            log.info("reconciler ---> {}", reconcilers);

            List<ObjectTypeNdSize> objectTypeSequence = builderConfig.getObjectTypeSequence();

            for (ReconcilerConfig rec : reconcilers) {

                if (!rec.isReconEnabled())
                    continue;

                Reconciler reconcilerBean = (Reconciler) springContext.getBean(rec.getBeanName());
                ReconResult reconResult = reconcilerBean.doRecon(new ReconInput(rec.isRetriggerFailedObjectEnabled()));

                if (reconResult == null) {
                    log.info("ReconResult is null for Reconciler :{}", rec);
                    continue;
                }

                log.info("reconResult :: {} for the rec : {}", reconResult, rec);

                for (ObjectTypeNdSize obj : objectTypeSequence) {

                    String objectType = obj.getType();
                    int batchSize = obj.getBatchSize();

                    log.info("ObjectType:{},BatchSize:{}", objectType, batchSize);

                    ReconData reconData = reconResult.getReconData(objectType);

                    if (reconData == null) {
                        log.info("No recon data obtained for object type :{}", objectType);
                        continue;
                    }

                    log.info("ObjectType:{},Add:{},Update:{},Delete:{}", objectType, reconData.isAddListEmpty() ? 0 : reconData.getAddList().size(),
                            reconData.isUpdateListEmpty() ? 0 : reconData.getUpdateList().size(), reconData.isDeleteListEmpty() ? 0 : reconData.getDeleteList().size());

                    if (!reconData.isDeleteListEmpty())
                        addDownStreamToDataBuilder(new BuilderStreamInput(OperationType.DELETE, reconData.getDeleteList(), batchSize), builderConfig);
                    if (!reconData.isUpdateListEmpty()) {
                        BuilderStreamInput builderStreamInput = new BuilderStreamInput(OperationType.UPDATE, batchSize);
                        List<ReconUpdateEventInput> updateList = reconData.getUpdateList();
                        for (ReconUpdateEventInput reconUpdateEventInput : updateList)
                            builderStreamInput.addEvent(reconUpdateEventInput);

                        addDownStreamToDataBuilder(builderStreamInput, builderConfig);
                    }
                    if (!reconData.isAddListEmpty())
                        addDownStreamToDataBuilder(new BuilderStreamInput(OperationType.ADD, reconData.getAddList(), batchSize), builderConfig);

//                    reconciler.reconEventsSubmitted(objectType, dbMaster);
//                    masterBuilderService.addPostReconInvokerCommand(reconciler, objectType);
                }
            }
        } catch (Exception e) {
            log.error("Exception while reconciling the for the builder : {}", builder, e);
            return false;
        }
        finally {
            builder.deactivateReconciliation();
            log.info("deactivateReconciliation -- {}", spec);
        }
        return true;
    }

    private void addDownStreamToDataBuilder(BuilderStreamInput builderStreamInput, DataBuilderConfig builderConfig) {

        downStreamInBatch(builderStreamInput, builderStreamInput.getBatchSize(), true, builderConfig);
    }

    private void downStreamInBatch(BuilderStreamInput builderStreamInput, int batchSize, boolean isReconEvent, DataBuilderConfig builderConfig) {

        List<EventInput> events = builderStreamInput.getEvents();
        log.info("builderQueueInputSize==={} batch==={} isRecon==={} ", events.size(), batchSize, isReconEvent);
        int begin = 0;
        int end = Math.min(batchSize, events.size());
        int count = 0;

        List<EventInput> obj = new ArrayList<>(events);
        do {
            count++;
            List<EventInput> subList = new ArrayList<>(obj.subList(begin, end));
            downStream(new DataBuilderStreamObject(new BuilderStreamInput(builderStreamInput.getOperationType(), subList, builderStreamInput.getBatchSize()), isReconEvent, builderConfig));
            begin = end;
            end = Math.min(end + batchSize, obj.size());
        } while (end <= obj.size() && end != begin);

        log.info("AllEvents:{},Batches:{}", events.size(), count);

    }

    private void downStream(DataBuilderStreamObject DataBuilderStreamObject) {

        streamBridge.send("reconTrigger-out-0", MessageBuilder.withPayload(DataBuilderStreamObject)
                .build());
    }
}
