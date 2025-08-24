package io.github.vignesh.scs.commons;

public class PersisterData {

    private EventInput eventInput;
    private OperationTypeAndStatus operationTypeAndStatus;
    private String errorReason;


    public PersisterData(EventInput eventInput, OperationTypeAndStatus operationTypeAndStatus, String errorReason) {
        this.eventInput = eventInput;
        this.operationTypeAndStatus = operationTypeAndStatus;
        this.errorReason = errorReason;
    }


    public EventInput getEventInput() {
        return eventInput;
    }

    public void setEventInput(EventInput eventInput) {
        this.eventInput = eventInput;
    }

    public OperationTypeAndStatus getOperationTypeAndStatus() {
        return operationTypeAndStatus;
    }

    public void setOperationTypeAndStatus(OperationTypeAndStatus operationTypeAndStatus) {
        this.operationTypeAndStatus = operationTypeAndStatus;
    }

    public String getErrorReason() {
        return errorReason;
    }

    public void setErrorReason(String errorReason) {
        this.errorReason = errorReason;
    }

    @Override
    public String toString() {
        return "PersisterData{" +
                "errorReason='" + errorReason + '\'' +
                ", eventInput=" + eventInput +
                ", operationTypeAndStatus=" + operationTypeAndStatus +
                '}';
    }
}
