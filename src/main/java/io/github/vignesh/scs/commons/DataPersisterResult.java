package io.github.vignesh.scs.commons;

import java.util.List;

public class DataPersisterResult {

    private final List<NameIDType> completedObjects;
    private List<FailedObject> failedObjects;
    private final List<PersisterNotificationStreams> eventsToNotify;

    public DataPersisterResult(List<NameIDType> completedObjects, List<FailedObject> failedObjects, List<PersisterNotificationStreams> eventsToNotify) {
        this.completedObjects = completedObjects;
        this.failedObjects = failedObjects;
        this.eventsToNotify = eventsToNotify;
    }

    public List<PersisterNotificationStreams> getEventsToNotify() {
        return eventsToNotify;
    }

    public List<NameIDType> getCompletedObjects() {
        return completedObjects;
    }

    public List<FailedObject> getFailedObjects() {
        return failedObjects;
    }
}