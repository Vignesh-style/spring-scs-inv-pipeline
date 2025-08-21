package io.github.vignesh.scs.data.builder;

import io.github.vignesh.scs.commons.DataBuilderResult;
import io.github.vignesh.scs.commons.ListenerEventsInput;
import io.github.vignesh.scs.commons.NameIDType;

public interface DataBuilder
{
    boolean isValidEvent(NameIDType nit, Object userObject);

    DataBuilderResult getDataflowAdd(NameIDType nit, Object userObject, boolean isReconEvent);

    DataBuilderResult getDataflowUpdate(NameIDType nit, Object discoveredUserObject, Object persistedUserObject, boolean isReconEvent);

    DataBuilderResult getDataflowDelete(NameIDType nit, Object userObject, boolean isReconEvent);
}