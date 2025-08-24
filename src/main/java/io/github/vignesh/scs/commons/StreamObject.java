package io.github.vignesh.scs.commons;

import java.io.Serial;
import java.io.Serializable;

public abstract class StreamObject implements Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;
    private final OperationType operationType;
    private final boolean isReconEvent;

    public StreamObject(OperationType operationType, boolean isReconEvent)
    {
        this.operationType = operationType;
        this.isReconEvent = isReconEvent;
    }

    public boolean isReconEvent()
    {
        return isReconEvent;
    }

    public OperationType getOperationType()
    {
        return operationType;
    }

    @Override
    public String toString() {
        return "StreamObject{" +
                "isReconEvent=" + isReconEvent +
                ", operationType=" + operationType +
                '}';
    }
}