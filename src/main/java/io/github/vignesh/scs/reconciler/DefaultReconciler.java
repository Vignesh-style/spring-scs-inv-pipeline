package io.github.vignesh.scs.reconciler;

import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.utils.BuilderUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

public abstract class DefaultReconciler implements Reconciler {

    public final Logger logger = LogManager.getLogger(getClass());

    public abstract DiscoveredInput getDiscoveredInput();
    public abstract PersistedInput getPersistedInput();

    @Override
    public ReconResult doRecon(ReconInput reconInput)
    {
        ReconResult reconResult = new ReconResult();

        DiscoveredInput discoveredInput = getDiscoveredInput();
        PersistedInput persistedInput = getPersistedInput();

        Map<String, Map<NameIDType, Object>> discoveredDataObjects = discoveredInput == null ? new HashMap<>() : discoveredInput.getDiscoveredDataMap();
        Map<String, Map<NameIDType, PersistedData>> persistedDataObjects = persistedInput == null ? new HashMap<>() : persistedInput.getPersistedDataMap();

        Set<String> objectTypes = new HashSet<>();
        objectTypes.addAll(discoveredDataObjects.keySet());
        objectTypes.addAll(persistedDataObjects.keySet());

        for (String objectType : objectTypes)
        {
            ReconData reconDataObj = new ReconData();

            Map<NameIDType, Object> discoveredListForObjectType = discoveredDataObjects.get(objectType);
            Map<NameIDType, PersistedData> persistedListForObjectType = persistedDataObjects.get(objectType);

            if(discoveredListForObjectType.isEmpty())
            {
                if(persistedListForObjectType.isEmpty())
                {
                    logger.info("Persisted and discovered both empty...{}", objectType);
                    continue;
                }

                logger.info("Adding all persistedListForObjectType list {} to DELETE", objectType);
                reconDataObj.addToDelList(getPersistedEvents(persistedListForObjectType));
                reconResult.addToReconDataMap(objectType, reconDataObj);
                continue;
            }

            else if(persistedListForObjectType.isEmpty())
            {
                logger.info("Adding all discoverdListForObjectType list {} to ADD", objectType);
                reconDataObj.addToAddList(getDiscoveredEvents(discoveredListForObjectType));
                reconResult.addToReconDataMap(objectType, reconDataObj);
                continue;
            }

            logger.info("Both list are not empty....{}", objectType);
            addReconData(objectType, discoveredListForObjectType, persistedListForObjectType, reconInput, reconDataObj);

            reconResult.addToReconDataMap(objectType, reconDataObj);
        }
        return reconResult;
    }

    public void addReconData(String objectType,Map<NameIDType, Object> discoverdListForObjectType, Map<NameIDType, PersistedData> persistedListForObjectType,
                             ReconInput reconInput, ReconData reconDataObj)
    {
        Set<NameIDType> toAdd = new HashSet<>();
        Set<NameIDType> toUpdate = new HashSet<>();
        Set<NameIDType> toDelete = new HashSet<>();

        BuilderUtils.diff(discoverdListForObjectType.keySet(), persistedListForObjectType.keySet(), toAdd, toDelete, toUpdate);

        List<EventInput> toAddList = getEvents(toAdd, discoverdListForObjectType);
        List<ReconUpdateEventInput> toUpdateList = new ArrayList<>();
        List<EventInput> toDeleteList = getEvents(toDelete, getPersistedNitToUserObject(persistedListForObjectType));

        for (NameIDType nameIDType : toUpdate)
        {
            PersistedData persistedData = persistedListForObjectType.get(nameIDType);
            logger.trace("Nit:{},PersistedData:{}", nameIDType, persistedData);

            OperationTypeAndStatus typeAndStatus = persistedData.getOperationTypeAndStatus();

            Status status = typeAndStatus.getStatus();
            if(!isValidStatus(status, reconInput.isRetriggerfailedObjects()))
                continue;

            switch (typeAndStatus.getOperationType())
            {
                case ADD:
                    toAddList.add(getEvent(nameIDType, discoverdListForObjectType.get(nameIDType)));
                    break;
                case UPDATE:
                    toUpdateList.add(getReconUpdateEvent(nameIDType, discoverdListForObjectType.get(nameIDType), persistedData.getUserObject()));
                    break;
                case DELETE:
                    toDeleteList.add(getEvent(nameIDType, persistedData.getUserObject()));
                    break;
                default :
                    break;
            }
        }

        reconDataObj.addToAddList(toAddList);
        reconDataObj.addToUpdateList(toUpdateList);
        reconDataObj.addToDelList(toDeleteList);

    }
    private Map<NameIDType, Object> getPersistedNitToUserObject(Map<NameIDType, PersistedData> persistedListForObjectType)
    {
        Map<NameIDType, Object> map = new HashMap<>();
        for(Map.Entry<NameIDType, PersistedData> entry : persistedListForObjectType.entrySet())
        {
            PersistedData persistedData = entry.getValue();
            map.put(persistedData.getNameIDType(), persistedData.getUserObject());
        }
        return map;
    }

//    @Override
//    public void reconEventsSubmitted(String objectType, DataBuilderMaster invDBMasterobj) {
//
//    }
//
//    @Override
//    public void persistenceCompleted(String objectType, DataBuilderMaster invDBMasterobj) {
//
//    }

    private boolean isValidStatus(Status status, boolean isRetriggerfailedObjects)
    {
        if(status == Status.PENDING)
            return true;

        return (status == Status.BUILDER_FAILED || status == Status.PERSISTER_FAILED) && isRetriggerfailedObjects;
    }

    protected ReconUpdateEventInput getReconUpdateEvent(NameIDType nameIDType, Object object, Object userObject)
    {
        return new ReconUpdateEventInput(nameIDType, object, userObject);
    }

    private List<EventInput> getEvents(Set<NameIDType> nitList, Map<NameIDType, Object> nitToUserObjMap)
    {
        List<EventInput> result = new ArrayList<>();
        if(nitList.isEmpty())
            return result;

        for (NameIDType nameIDType : nitList)
            result.add(getEvent(nameIDType, nitToUserObjMap.get(nameIDType)));

        return result;
    }

    private EventInput getEvent(NameIDType nameIDType, Object userObject) {
        return new EventInput(nameIDType, userObject);
    }

    public List<EventInput> getDiscoveredEvents(Map<NameIDType, Object> discoverdListForObjectType)
    {
        List<EventInput> events = new ArrayList<>();
        for (Map.Entry<NameIDType, Object> entry : discoverdListForObjectType.entrySet())
            events.add(getEvent(entry.getKey(), entry.getValue()));

        return events;
    }

    public List<EventInput> getPersistedEvents(Map<NameIDType, PersistedData> persistedListForObjectType) {

        List<EventInput> events = new ArrayList<>();
        for (Map.Entry<NameIDType, PersistedData> entry : persistedListForObjectType.entrySet())
            events.add(getEvent(entry.getKey(), entry.getValue().getUserObject()));

        return events;
    }

}
