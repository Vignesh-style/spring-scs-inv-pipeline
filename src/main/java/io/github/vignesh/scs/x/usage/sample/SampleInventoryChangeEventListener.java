package io.github.vignesh.scs.x.usage.sample;

import com.google.gson.Gson;
import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.config.BuilderConfig;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.listener.ListenerAccumulator;
import io.github.vignesh.scs.online.MasterOnlineService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

//@Component("SampleInventoryChangeEventListener")
public class SampleInventoryChangeEventListener extends ListenerAccumulator implements BeanNameAware
{

    private final BuilderConfig builderConfig;

    private final MasterOnlineService onlineService;

    @Autowired
    public SampleInventoryChangeEventListener(BuilderConfig builderConfig, MasterOnlineService onlineService) {
        this.builderConfig = builderConfig;
        this.onlineService = onlineService;
    }

    private static final Logger logger = LogManager.getLogger();
    private String beanName;

    @KafkaListener(id = "SampleEndDataBuilderListener", topics = "NonTelecomObject")
    public void eventOccurred(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        try
        {
            Object value = record.value();

            String valueString = (String) value;
            Map valueMap = new Gson().fromJson(valueString, Map.class);

            String name = (String) valueMap.get("Name");
            String id = (String) valueMap.get("Id");
            String type = (String) valueMap.get("type");

            OperationType operationType = OperationType.ADD;

            NameIDType nit = new NameIDType(name, Long.parseLong(id), type);

            List<String> builders = builderConfig.getListenerToBuilderMap().get(beanName);
            Map<String, DataBuilderConfig> builderConfigurations = builderConfig.getBuilderConfigurations();

            List<DataBuilderConfig> builderConfigs = new ArrayList<>();
            for (String builder : builders) {
                DataBuilderConfig inventoryDataBuilderConfig = builderConfigurations.get(builder);
                builderConfigs.add(inventoryDataBuilderConfig);
            }

            onlineService.submitInput(new BuilderStreamInput(operationType, Collections.singletonList(new EventInput(nit, nit)), 1), builderConfigs);
            ack.acknowledge();
        }
        catch (Exception e)
        {
            logger.error("Exception", e);
        }

    }

    @Override
    public List<BuilderStreamInput> accumulateStreamInputInBatch(List<GenericEvent> events) {
        return List.of();
    }

    @Override
    public boolean isBatchRequired() {
        return false;
    }


    @Override
    public void setBeanName(@NotNull String name) {
        this.beanName = name;
    }
}
