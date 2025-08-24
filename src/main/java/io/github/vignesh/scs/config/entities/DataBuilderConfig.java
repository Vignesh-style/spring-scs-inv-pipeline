package io.github.vignesh.scs.config.entities;

import java.util.List;

public class DataBuilderConfig {

    private String name;
    private String builderBeanName;
    private String persisterBeanName;
    private String channelName;
    private String isBuildingEnabled;
    private int dataBuilderThreadPoolSize;
    private String summarizationRequired;
    private List<String> parentBuilders;
    private List<ReconcilerConfig> reconcilers;
    private List<ListenerConfig> listeners;
    private List<ObjectTypeNdSize> objectTypeSequence;


    public List<String> getParentBuilders() {
        return parentBuilders;
    }

    public void setParentBuilders(List<String> parentBuilders) {
        this.parentBuilders = parentBuilders;
    }

    public String getSummarizationRequired() {
        return summarizationRequired;
    }

    public void setSummarizationRequired(String summarizationRequired) {
        this.summarizationRequired = summarizationRequired;
    }

    public boolean isSummarizationRequired(){
        return summarizationRequired.equalsIgnoreCase("true");
    }

    public String getBuilderBeanName() {
        return builderBeanName;
    }

    public void setBuilderBeanName(String builderBeanName) {
        this.builderBeanName = builderBeanName;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }


    public int getDataBuilderThreadPoolSize() {
        return dataBuilderThreadPoolSize;
    }

    public void setDataBuilderThreadPoolSize(int dataBuilderThreadPoolSize) {
        this.dataBuilderThreadPoolSize = dataBuilderThreadPoolSize;
    }

    public String getIsBuildingEnabled() {
        return isBuildingEnabled;
    }

    public void setIsBuildingEnabled(String isBuildingEnabled) {
        this.isBuildingEnabled = isBuildingEnabled;
    }

    public boolean isBuildingEnabled(){
        return isBuildingEnabled.equalsIgnoreCase("true");
    }

    public List<ListenerConfig> getListeners() {
        return listeners;
    }

    public void setListeners(List<ListenerConfig> listeners) {
        this.listeners = listeners;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ObjectTypeNdSize> getObjectTypeSequence() {
        return objectTypeSequence;
    }

    public void setObjectTypeSequence(List<ObjectTypeNdSize> objectTypeSequence) {
        this.objectTypeSequence = objectTypeSequence;
    }

    public String getPersisterBeanName() {
        return persisterBeanName;
    }

    public void setPersisterBeanName(String persisterBeanName) {
        this.persisterBeanName = persisterBeanName;
    }

    public List<ReconcilerConfig> getReconcilers() {
        return reconcilers;
    }

    public void setReconcilers(List<ReconcilerConfig> reconcilerConfigs) {
        this.reconcilers = reconcilerConfigs;
    }

    @Override
    public String toString() {
        return "DataBuilderConfig{" +
                "builderBeanName='" + builderBeanName + '\'' +
                ", name='" + name + '\'' +
                ", persisterBeanName='" + persisterBeanName + '\'' +
                ", channelName='" + channelName + '\'' +
                ", isBuildingEnabled='" + isBuildingEnabled + '\'' +
                ", dataBuilderThreadPoolSize=" + dataBuilderThreadPoolSize +
                ", summarizationRequired='" + summarizationRequired + '\'' +
                ", parentBuilders=" + parentBuilders +
                ", reconcilers=" + reconcilers +
                ", listeners=" + listeners +
                ", objectTypeSequence=" + objectTypeSequence +
                '}';
    }
}
