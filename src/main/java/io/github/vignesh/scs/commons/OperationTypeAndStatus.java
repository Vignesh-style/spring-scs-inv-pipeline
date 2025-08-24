package io.github.vignesh.scs.commons;


public class OperationTypeAndStatus {

    private final OperationType operationType;
    private final Status status;
    private Object additionalInfo;
    private String key;

    public OperationTypeAndStatus(OperationType operationType, Status status)
    {
        this.operationType = operationType;
        this.status = status;
        this.key = operationType.name() + '$' + status.name();
    }

    public OperationTypeAndStatus(OperationType operationType, Status status, Object additionalInfo)
    {
        this.operationType = operationType;
        this.status = status;
        this.additionalInfo = additionalInfo;
        this.key = operationType.name() + '$' + status.name();
    }

    public OperationType getOperationType()
    {
        return operationType;
    }

    public Status getStatus()
    {
        return status;
    }

    public Object getAdditionalInfo()
    {
        return additionalInfo;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public static boolean isCurrentAndPreviousStateEqual(OperationTypeAndStatus current, OperationTypeAndStatus previous)
    {
        return current.getOperationType() == previous.getOperationType() && current.getStatus() == previous.getStatus();
    }

    public static boolean isDeleteCompletedState(OperationTypeAndStatus currentState)
    {
        return currentState.getOperationType() == OperationType.DELETE && currentState.getStatus() == Status.COMPLETED;
    }

    @Override
    public String toString()
    {
        StringBuilder builder = new StringBuilder();
        builder.append("OperationTypeAndStatus [operationType=");
        builder.append(operationType);
        builder.append(", status=");
        builder.append(status);
        builder.append("]");
        return builder.toString();
    }

}
