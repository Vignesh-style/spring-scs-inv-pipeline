package io.github.vignesh.scs.commons;

public enum DAOEventType {

    ADD,
    DELETE,
    UPDATE;

    boolean isAdd() {
        return this == ADD;
    }

    boolean isDelete() {
        return this == DELETE;
    }
    boolean isUpdate(){
        return this == UPDATE;
    }
}