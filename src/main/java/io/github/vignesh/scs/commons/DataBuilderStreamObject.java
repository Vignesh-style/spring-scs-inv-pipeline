package io.github.vignesh.scs.commons;


import io.github.vignesh.scs.config.entities.DataBuilderConfig;

import java.io.Serial;
import java.util.Map;

public class DataBuilderStreamObject extends StreamObject {

    @Serial
    private static final long serialVersionUID = 1L;
    final BuilderStreamInput builderStreamInput;
    public DataBuilderConfig builderInformation;

    public DataBuilderStreamObject(BuilderStreamInput builderStreamInput, boolean isReconEvent, DataBuilderConfig builderInfo)
    {
        super(builderStreamInput.getOperationType(), isReconEvent);
        this.builderStreamInput = builderStreamInput;
        this.builderInformation = builderInfo;
    }

    public DataBuilderConfig getBuilderInformation() {
        return builderInformation;
    }

    public void setBuilderInformation(DataBuilderConfig builderInformation) {
        this.builderInformation = builderInformation;
    }

    public BuilderStreamInput getBuilderQueueInput() {
        return builderStreamInput;
    }

    public Map<NameIDType, Object> getNitToEventMap() {
        return builderStreamInput.getNitToEventMap();
    }

    @Override
    public String toString() {
        return "DataBuilderStreamObject{" +
                "builderInformation=" + builderInformation +
                ", builderStreamInput=" + builderStreamInput +
                ", isReconEvent=" + isReconEvent() +
                ", operationType=" + getOperationType() +
                '}';
    }
}
