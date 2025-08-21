package io.github.vignesh.scs.commons;

public class ReconUpdateEventInput extends EventInput {

    private final Object persistedUserObject;

    public ReconUpdateEventInput(NameIDType nameIdType, Object event, Object persistedUserObject)
    {
        super(nameIdType, event);
        this.persistedUserObject = persistedUserObject;
    }

    public Object getPersistedUserObject()
    {
        return persistedUserObject;
    }
}
