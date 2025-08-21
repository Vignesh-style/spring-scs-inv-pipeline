package io.github.vignesh.scs.commons;

public class PersistedData {

    private final NameIDType nameIDType;
    private final OperationTypeAndStatus operationTypeAndStatus;
    private final Object userObject;

    public PersistedData(NameIDType nameIDType, OperationTypeAndStatus operationTypeAndStatus, Object userObject)
    {
        this.nameIDType = nameIDType;
        this.operationTypeAndStatus = operationTypeAndStatus;
        this.userObject = userObject;
    }

    public NameIDType getNameIDType()
    {
        return nameIDType;
    }

    public OperationTypeAndStatus getOperationTypeAndStatus()
    {
        return operationTypeAndStatus;
    }

    public Object getUserObject()
    {
        return userObject;
    }

}
