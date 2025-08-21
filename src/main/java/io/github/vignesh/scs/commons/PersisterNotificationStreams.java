package io.github.vignesh.scs.commons;

public class PersisterNotificationStreams extends GenericEvent
{
    private final NameIDType nameIDType;
    private final  OperationType operationType;
    private final Object objectToNotify;
    private long receivedTime;

    public PersisterNotificationStreams(NameIDType nameIDType,  OperationType operationType, Object objectToNotify)
    {
        this.nameIDType = nameIDType;
        this.operationType = operationType;
        this.objectToNotify = objectToNotify;
    }

    public NameIDType getNameIDType() {
        return nameIDType;
    }

    public Object getObjectToNotify() {
        return objectToNotify;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public long getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(long receivedTime) {
        this.receivedTime = receivedTime;
    }

    @Override
    public String toString() {
        return "PersisterNotificationStreams{" +
                "nameIDType=" + nameIDType +
                ", operationType=" + operationType +
                ", objectToNotify=" + objectToNotify +
                ", receivedTime=" + receivedTime +
                '}';
    }
}