package io.github.vignesh.scs.config;

import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.config.entities.ListenerConfig;
import io.github.vignesh.scs.config.entities.ReconcilerConfig;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.*;

@SuppressWarnings("FieldMayBeFinal")
@Component
@ConfigurationProperties(prefix = "scs-builder")
public class BuilderConfig {

    private static final Logger log = LogManager.getLogger(BuilderConfig.class);

    private Map<String, List<ReconcilerConfig>> builderToReconcilerConfigurations = new HashMap<>();
    private Map<String, DataBuilderConfig> builderConfigurations = new HashMap<>();
    private Map<String, List<ListenerConfig>> listenersConfigurations = new HashMap<>();
    private Map<String, List<String>> listenerToBuilderMap = new HashMap<>();
    private List<DataBuilderConfig> dataBuildersList;

    public List<DataBuilderConfig> getDataBuildersList() {
        return dataBuildersList;
    }

    public void setDataBuildersList(List<DataBuilderConfig> dataBuildersList) {
        this.dataBuildersList = dataBuildersList;
    }

    public Map<String, List<String>> getListenerToBuilderMap() {
        return listenerToBuilderMap;
    }

    public Map<String, DataBuilderConfig> getBuilderConfigurations() {
        return builderConfigurations;
    }

    public Map<String, List<ReconcilerConfig>> getBuilderToReconcilerConf() {
        return builderToReconcilerConfigurations;
    }

    public Map<String, List<ListenerConfig>> getListenersConfigurations() {
        return listenersConfigurations;
    }

    @PostConstruct
    public void populateMaps() {

        Set<String> disabledBuilders = new HashSet<>();

        if (dataBuildersList != null) {

            for (DataBuilderConfig config : dataBuildersList) {

                log.info("DataBuilderConfig -- {}", config);

                String builderName = config.getName();
                if (!config.isBuildingEnabled()) {
                    log.warn(" builder disable for the builder : {}", builderName);
                    disabledBuilders.add(config.getName());
                    continue;
                }

                List<String> parentBuilders = config.getParentBuilders();
                Set<String> activeParentBuilders = new HashSet<>(parentBuilders);

                for (String pB : parentBuilders) {

                    if (disabledBuilders.contains(pB)){
                        log.warn("disabled builder is in the dependencies we're proceeding by breaking the dependencies !");
                        log.warn("breaking parent :: [{}] ------/----> child :: [{}]", pB, config.getName());
                        activeParentBuilders.remove(pB);
                    }

                }

                config.setParentBuilders(activeParentBuilders.stream().toList());

                builderConfigurations.put(builderName, config);

                if (config.getReconcilers() != null) builderToReconcilerConfigurations.put(builderName, config.getReconcilers());


                if (config.getListeners() != null) listenersConfigurations.put(builderName, config.getListeners());


                for (ListenerConfig listener : config.getListeners()) {
                    listenerToBuilderMap
                            .computeIfAbsent(listener.getBeanName(), k -> new ArrayList<>())
                            .add(builderName);
                }
            }
        }
    }
}
