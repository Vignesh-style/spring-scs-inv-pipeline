package io.github.vignesh.scs.data.persister;

import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.utils.BuilderUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class MasterPersisterService {

    @Autowired
    ApplicationContext springContext;
    
    private static final Logger log = LogManager.getLogger(MasterPersisterService.class);
    private final StreamBridge streamBridge;

    public MasterPersisterService(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @Bean
    public Consumer<StreamObject> persisterIn0() {

        return msg -> {

            log.info("Persisting message: {} ", msg);

            DataPersisterStreamObject payLoadStream = (DataPersisterStreamObject) msg;
            log.info("Persisting message payLoadStream : {} ", payLoadStream);

            if (payLoadStream.isBuilderPreProcessingEventsNotification) {
                summarize(payLoadStream.getPersistDataList(), payLoadStream.builderInformation);
                return;
            }

            log.info("payLoadStream received for operation {} & persister {} :: {}", payLoadStream.getOperationType(), payLoadStream.builderInformation.getPersisterBeanName(), payLoadStream.getEvents());

            List<DataBuilderResult> dataToPersist = payLoadStream.getDataToPersist();
            
            if(BuilderUtils.nullOrEmpty(dataToPersist))
               return;

            DataPersisterResult result = null;
            String persisterBeanName = payLoadStream.builderInformation.getPersisterBeanName();
            DataPersister persister = springContext.getBean(persisterBeanName, DataPersister.class);
            

            long startTime = System.currentTimeMillis();
            switch (payLoadStream.getOperationType())
            {
                case ADD :
                    result = persister.doWorkFlowAdd(dataToPersist);
                    break;
                case UPDATE :
                    result = persister.doWorkFlowUpdate(dataToPersist);
                    break;
                case DELETE :
                    result = persister.doWorkFlowDelete(dataToPersist);
                    break;
                default:
                    break;
            }

            long checkPointTime = System.currentTimeMillis();
            log.info("payLoadStream work completion for operation {} & persister {} :: {}", payLoadStream.getOperationType(), persisterBeanName, payLoadStream.getEvents());
            log.info("payLoadStream work completion by : {} & size : {}", checkPointTime - startTime, dataToPersist.size());

            summarizeResult(result, payLoadStream.getOperationType(), payLoadStream.getNitToEventMap(), payLoadStream.getNitToAdditionalInfoMap(), payLoadStream.builderInformation);
            log.info("storeStatus completion for payLoadStream in  : {} :: {}", System.currentTimeMillis() - checkPointTime, persisterBeanName);

            if (result == null) return;

            List<PersisterNotificationStreams> eventsToNotify = result.getEventsToNotify();
            log.debug("Events to notify : {}", eventsToNotify);
            String channelName = payLoadStream.builderInformation.getChannelName();

            if(channelName == null || channelName.isEmpty() || BuilderUtils.nullOrEmpty(eventsToNotify))
                return;

            log.info("payLoadStream for {} : sized {} submitting to ---> channel Name : {}",persisterBeanName, eventsToNotify.size(), channelName);

            long endTime = System.currentTimeMillis();
            log.info("Time taken to all persistence ObjectType :{}, OperationType:{}, Count:{}, :{}ms", dataToPersist.get(0).getNameIDType().getType(), payLoadStream.getOperationType(), dataToPersist.size(), (endTime - startTime));

            notifyStreams(eventsToNotify, channelName);
        };
    }

    private void notifyStreams(List<PersisterNotificationStreams> eventsToNotify, String channelName) {

        long startNotify = System.currentTimeMillis();
        log.info("Notifying events....{}", eventsToNotify.size());

        streamBridge.send(channelName, MessageBuilder
                .withPayload(eventsToNotify)
                .setHeader(MessageHeaders.CONTENT_TYPE, "application/json")
                .build());

        long endNotify = System.currentTimeMillis();
        log.info("Time taken to notify {} events : {} ", eventsToNotify.size(), (endNotify - startNotify));
    }

    private void summarize(List<PersisterData> persistDataList, DataBuilderConfig builderInformation) {
        if (builderInformation.isSummarizationRequired()) {
            DataPersister persister = springContext.getBean(builderInformation.getPersisterBeanName(), DataPersister.class);
            persister.updateState(persistDataList);
        }
    }

    private void summarizeResult(DataPersisterResult result, OperationType operationType, Map<NameIDType, Object> map, Map<NameIDType, Object> nitToAdditionalInfoMap, DataBuilderConfig builderInformation)
    {
        if (result == null) return;

        log.info("DataPersisterResult : result :: : {} : {},  : {} : {}", "completed", result.getCompletedObjects().size(), "failed", result.getFailedObjects().size());

        List<PersisterData> dataList = new ArrayList<>();

        List<NameIDType> completedObjects = result.getCompletedObjects();
        if(BuilderUtils.nullOrEmpty(completedObjects))
        {
            for (NameIDType nameIDType : completedObjects)
            {
                OperationTypeAndStatus status =  new OperationTypeAndStatus(operationType, Status.COMPLETED, nitToAdditionalInfoMap.get(nameIDType));
                PersisterData dbPersistData = new PersisterData(getEventInputObject(nameIDType, map), status, null);
                dataList.add(dbPersistData);
            }
        }

        List<FailedObject> failedObjects = result.getFailedObjects();
        if(BuilderUtils.nullOrEmpty(failedObjects))
        {
            for (FailedObject failedObject : failedObjects) {

                NameIDType nit = failedObject.getNit();
                OperationTypeAndStatus status = failedObject.getTypeAndStatus();
                String errorReason = failedObject.getErrorReason();

                PersisterData data = new PersisterData(getEventInputObject(nit, map), status, errorReason);
                dataList.add(data);
            }
        }

        log.info("dataList : {}", dataList.size());
        summarize(dataList, builderInformation);
    }

    private EventInput getEventInputObject(NameIDType nameIDType, Map<NameIDType, Object> nitToEventMap) {
        return new EventInput(nameIDType, nitToEventMap.get(nameIDType));
    }
}
