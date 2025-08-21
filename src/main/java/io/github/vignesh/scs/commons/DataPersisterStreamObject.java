package io.github.vignesh.scs.commons;

import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.utils.BuilderUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataPersisterStreamObject extends StreamObject
{
    private static final long serialVersionUID = -7113369073442926348L;
    final List<EventInput> Events;
    final List<DataBuilderResult> dataToPersist;
    final Map<NameIDType, Object> nitToAdditionalInfoMap = new HashMap<>();
    final List<PersisterData> persistDataList;
    public final boolean isBuilderPreProcessingEventsNotification;
    public DataBuilderConfig builderInformation;

    //todo we can have another queue object for this case handling ...

    public DataPersisterStreamObject(OperationType operationType, List<EventInput> Events, List<DataBuilderResult> Data, boolean isReconEvent, DataBuilderConfig builderInfo)
    {
        super(operationType, isReconEvent);
        this.dataToPersist = Data;
        this.Events = Events;
        this.persistDataList = new ArrayList<>();
        this.isBuilderPreProcessingEventsNotification = false;
        this.builderInformation = builderInfo;
        fillNitToAdditionalInfoMap();
    }

    public DataPersisterStreamObject(List<PersisterData> persistDataList, DataBuilderConfig builderInfo)
    {
        super(null, false);
        this.isBuilderPreProcessingEventsNotification = true;
        this.persistDataList = persistDataList;
        this.dataToPersist = null;
        this.Events = new ArrayList<>();
        this.builderInformation = builderInfo;
    }

    private void fillNitToAdditionalInfoMap()
    {
        if(BuilderUtils.isCollectionNullOrEmpty(dataToPersist))
            return;

        for (DataBuilderResult DataBuilderResult : dataToPersist)
        {
            nitToAdditionalInfoMap.put(DataBuilderResult.getNameIDType(), DataBuilderResult.getTypeAndStatus().getAdditionalInfo());
        }
    }

    public List<DataBuilderResult> getDataToPersist()
    {
        return dataToPersist;
    }

    public List<EventInput> getEvents() {
        return Events;
    }

    public Map<NameIDType, Object> getNitToEventMap()
    {
        return BuilderUtils.getNitToEventMap(Events);
    }

    public Map<NameIDType, Object> getNitToAdditionalInfoMap()
    {
        return nitToAdditionalInfoMap;
    }

    public List<PersisterData> getPersistDataList() {
        return persistDataList;
    }

    @Override
    public String toString() {
        return "DataPersisterStreamObject{" +
                "builderInformation=" + builderInformation +
                ", Events=" + Events +
                ", dataToPersist=" + dataToPersist +
                ", nitToAdditionalInfoMap=" + nitToAdditionalInfoMap +
                ", persistDataList=" + persistDataList +
                ", isBuilderPreProcessingEventsNotification=" + isBuilderPreProcessingEventsNotification +
                ", isReconEvent=" + isReconEvent() +
                ", operationType=" + getOperationType() +
                '}';
    }
}