package io.github.vignesh.scs.commons;

import java.io.Serializable;

public class DataBuilderResult implements Serializable
{
    private static final long serialVersionUID = 1L;
    private final NameIDType nameIDType;
    private final Object Data;
    private final boolean isSuccess;
    private final String errorReason;
    private final OperationTypeAndStatus typeAndStatus;

    public DataBuilderResult(NameIDType nameIDType, OperationTypeAndStatus typeAndStatus, Object Data, boolean isSuccess, String errorReason)
    {
        this.nameIDType = nameIDType;
        this.typeAndStatus = typeAndStatus;
        this.Data = Data;
        this.isSuccess = isSuccess;
        this.errorReason = errorReason;
    }

    public OperationTypeAndStatus getTypeAndStatus()
    {
        return typeAndStatus;
    }

    public Object getData() {
        return Data;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public String getErrorReason() {
        return errorReason;
    }

    public NameIDType getNameIDType()
    {
        return nameIDType;
    }

    @Override
    public String toString() {
        return "DataBuilderResult{" +
                "Data=" + Data +
                ", nameIDType=" + nameIDType +
                ", isSuccess=" + isSuccess +
                ", errorReason='" + errorReason + '\'' +
                ", typeAndStatus=" + typeAndStatus +
                '}';
    }
}