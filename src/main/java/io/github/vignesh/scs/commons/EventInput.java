package io.github.vignesh.scs.commons;

import java.io.Serial;
import java.io.Serializable;

public class EventInput implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final NameIDType nameIdType;
    private final Object event;

    public EventInput(NameIDType nameIdType, Object event)
    {
        this.nameIdType = nameIdType;
        this.event = event;
    }

    public NameIDType getNameIdType() {
        return nameIdType;
    }

    public Object getEvent() {
        return event;
    }

    @Override
    public String toString() {
        return "EventInput{" +
                "nameIdType=" + nameIdType +
                ", event=" + event +
                '}';
    }

}
