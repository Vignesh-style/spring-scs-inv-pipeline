package io.github.vignesh.scs.commons;

import io.github.vignesh.scs.utils.BuilderUtils;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class BuilderStreamInput implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final OperationType operationType;
    private List<EventInput> events;
    private final int batchSize;

    public BuilderStreamInput(OperationType operationType, int batchSize) {
        this.operationType = operationType;
        this.batchSize = batchSize;
    }

    public BuilderStreamInput(OperationType operationType, List<EventInput> events, int batchSize) {
        this.operationType = operationType;
        this.events = events;
        this.batchSize = batchSize;
    }


    public void addEvent(EventInput eventInput)
    {
        if(BuilderUtils.nullOrEmpty(events))
            events = new ArrayList<>();

        events.add(eventInput);
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public List<EventInput> getEvents() {
        return events;
    }

    public Map<NameIDType, Object> getNitToEventMap()
    {
        return BuilderUtils.getNitToEventMap(events);
    }

    public int getBatchSize()
    {
        return batchSize;
    }

    public String getObjectType()
    {
        if(BuilderUtils.nullOrEmpty(events))
            return events.get(0).getNameIdType().getType();

        return null;
    }

    public Map<NameIDType, EventInput> getNitToEventInputMap()
    {
        if(BuilderUtils.nullOrEmpty(events))
            return Collections.emptyMap();

        Map<NameIDType, EventInput> result = new HashMap<NameIDType, EventInput>();
        for (EventInput eventInput : events)
            result.put(eventInput.getNameIdType(), eventInput);

        return result;
    }

    @Override
    public String toString() {
        return "BuilderStreamInput{" +
                "batchSize=" + batchSize +
                ", operationType=" + operationType +
                ", events=" + events +
                '}';
    }
}