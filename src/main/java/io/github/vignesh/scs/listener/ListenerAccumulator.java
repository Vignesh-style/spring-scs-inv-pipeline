package io.github.vignesh.scs.listener;

import io.github.vignesh.scs.commons.BuilderStreamInput;
import io.github.vignesh.scs.commons.GenericEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public abstract class ListenerAccumulator {

    protected final Logger logger = LogManager.getLogger(getClass());

    //todo enhancement--batch processing the online events handling
    public abstract boolean isBatchRequired();
    public abstract List<BuilderStreamInput> accumulateStreamInputInBatch(List<GenericEvent> events);

}