package io.github.vignesh.scs.data.builder;

import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.utils.BuilderUtils;
import jakarta.annotation.PreDestroy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

@Service
public class MasterBuilderService {

    @Autowired
    ApplicationContext springContext;

    private final StreamBridge streamBridge;
    private static final Logger log = LogManager.getLogger(MasterBuilderService.class);
    private static final ExecutorService dataBuilderPool = Executors.newFixedThreadPool(10);

    public MasterBuilderService(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @PreDestroy
    public void shutdown() {
        dataBuilderPool.shutdown();
        log.info("MasterBuilderService dataBuilderPool shuttingDown: success");
    }

    @Bean
    public Consumer<StreamObject> builderIn0() {
        return msg -> {

            log.info("Builder processing: {}", msg);

            OperationType operationType = msg.getOperationType();

            DataBuilderStreamObject streamPayload = (DataBuilderStreamObject) msg;

            log.info("Builder processing streamPayload: {}", streamPayload);


            String builderBeanName = streamPayload.builderInformation.getBuilderBeanName();
            Map<NameIDType, Object> nitToEventMap = streamPayload.getNitToEventMap();
            Set<NameIDType> nitSet = nitToEventMap.keySet();

            log.info("Builder Event received for ----> {} :: payLoad : {} :: {} : {}", builderBeanName, streamPayload.getBuilderQueueInput().getEvents(), streamPayload.getBuilderQueueInput().getOperationType(), nitToEventMap);

            if(BuilderUtils.nullOrEmpty(nitSet))
                return;

            List<DataBuilderJob> dataBuilderJobs = getDataBuilderJobs(streamPayload.getBuilderQueueInput(), operationType, streamPayload.isReconEvent(), streamPayload.builderInformation, streamBridge);

            long startTime = System.currentTimeMillis();
            List<DataBuilderResult> executeJobs = executeJobs(dataBuilderJobs);
            long endTime = System.currentTimeMillis();

            log.info("Time taken by builder isReconEvent :{}, ObjectType :{}, OperationType:{}, Count:{}, BuilderJobsCount:{}, ExecuteJobsCount:{} is {}ms", streamPayload.isReconEvent(), new ArrayList<>(nitSet).get(0).getType(), operationType, nitSet.size(), dataBuilderJobs.size(), executeJobs.size(), (endTime - startTime));

            addInDownStream(operationType, streamPayload.getBuilderQueueInput().getEvents(), executeJobs, streamPayload.isReconEvent(), streamPayload.builderInformation);

        };
    }

    private List<DataBuilderJob> getDataBuilderJobs(BuilderStreamInput builderStreamInput, OperationType operationType, boolean reconEvent, DataBuilderConfig builderInformation, StreamBridge streamBridge)
    {
        OperationTypeAndStatus status = operationType == OperationType.ADD ? new OperationTypeAndStatus(OperationType.ADD, Status.PENDING) :
                operationType == OperationType.UPDATE ? new OperationTypeAndStatus(OperationType.UPDATE, Status.PENDING) :
                        new OperationTypeAndStatus(OperationType.DELETE, Status.PENDING);

        List<DataBuilderJob> jobs = new ArrayList<>();
        Map<NameIDType, EventInput> nitToEventInputMap = builderStreamInput.getNitToEventInputMap();
        List<PersisterData> dbDataList = new ArrayList<>();

        DataBuilder builder = springContext.getBean(builderInformation.getBuilderBeanName(), DataBuilder.class);

        for (Map.Entry<NameIDType, EventInput> entry : nitToEventInputMap.entrySet())
        {
            try {
                NameIDType nameIDType = entry.getKey();
                EventInput value = entry.getValue();
                Object event = value.getEvent();

                if(!reconEvent)
                {
                    boolean validInput = builder.isValidEvent(nameIDType, value.getEvent());
                    if(!validInput)
                    {
                        log.info("Invalid input for builder:{}, NIT:{}, OperType:{}", builderInformation.getName(), nameIDType, operationType);
                        continue;
                    }
                }


                log.info("nit : {}, event : {}, status : {}", nameIDType, event, status);

                PersisterData dbPersistData = new PersisterData(new EventInput(nameIDType, event), status, null);
                dbDataList.add(dbPersistData);


                DataBuilderJob additionDataBuilderJob = new DataBuilderJob(operationType, nameIDType, event, reconEvent && operationType == OperationType.UPDATE ? ((ReconUpdateEventInput)value).getPersistedUserObject() : null , builder, builderInformation, reconEvent, streamBridge);
                jobs.add(additionDataBuilderJob);

            } catch (Exception e) {
               log.error("Exception while processing jobs : {}", entry, e);
            }
        }

        DataPersisterStreamObject persisterQueueObject = new DataPersisterStreamObject(dbDataList, builderInformation);
        log.info("downStreaming :: {}", persisterQueueObject);
        addInDownStream(persisterQueueObject);

        return jobs;
    }


    private<T> List<T> executeJobs(List<? extends Callable<T>> jobs)
    {
        List<T> list = new ArrayList<T>();
        try
        {
            List<Future<T>> futures = dataBuilderPool.invokeAll(jobs);
            for(Future<T> future : futures)
            {
                try
                {
                    T t = future.get();
                    if(t != null)
                        list.add(t);
                }
                catch (ExecutionException e)
                {
                    log.catching(e);
                }
            }
        }
        catch (InterruptedException e)
        {
            log.catching(e);
        }
        return list;
    }


    public void addInDownStream(StreamObject downStream)
    {
        streamBridge.send("builder-out-0", downStream);
    }

    private void addInDownStream(OperationType operationType, List<EventInput> events, List<DataBuilderResult> jobsResult, boolean isReconEvent, DataBuilderConfig builderInformation)
    {
        if(BuilderUtils.nullOrEmpty(jobsResult))
            return;

        Iterator<DataBuilderResult> iterator = jobsResult.iterator();

        while(iterator.hasNext())
        {
            DataBuilderResult next = iterator.next();
            if(!next.isSuccess())
            {
                iterator.remove();
            }
        }

        if(jobsResult.isEmpty())
            return;

        DataPersisterStreamObject dataPersisterStreamObject = new DataPersisterStreamObject(operationType, events, jobsResult, isReconEvent, builderInformation);

        log.info("addInDownStream  :: {}", dataPersisterStreamObject);
        addInDownStream(dataPersisterStreamObject);
    }
}
