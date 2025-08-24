package io.github.vignesh.scs.commons;



import io.github.vignesh.scs.utils.BuilderUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PersistedInput {

    private Map<String, List<PersistedData>> persistedData;

    public void addPersistedData(String objectType, PersistedData input)
    {
        if(persistedData == null)
            persistedData = new HashMap<String, List<PersistedData>>();

        List<PersistedData> list = persistedData.get(objectType);
        if(list == null)
        {
            list = new ArrayList<>();
            persistedData.put(objectType, list);
        }

        list.add(input);
    }

    public void addAllPersistedData(String objectType, List<PersistedData> inputs)
    {
        if(persistedData == null)
            persistedData = new HashMap<String, List<PersistedData>>();

        List<PersistedData> list = persistedData.get(objectType);
        if(list == null)
        {
            list = new ArrayList<>();
            persistedData.put(objectType, list);
        }

        list.addAll(inputs);
    }

    public List<PersistedData> getPersistedDataForObjectType(String objectType)
    {
        return persistedData == null ? new ArrayList<PersistedData>() : persistedData.get(objectType) ;
    }

    public Map<String, List<PersistedData>> getPersistedData()
    {
        return persistedData == null ? new HashMap<String, List<PersistedData>>() : persistedData;
    }

    public Object getUserObjectForNameIdType(NameIDType nameIDType)
    {
        if(persistedData == null)
            return null;

        List<PersistedData> list = persistedData.get(nameIDType.getType());
        if(BuilderUtils.isCollectionNullOrEmpty(list))
            return null;

        for (PersistedData persistedData : list)
        {
            if(persistedData.getNameIDType().equals(nameIDType))
                return persistedData.getUserObject();
        }

        return null;
    }

    public Map<NameIDType, Object> getNameIdTypeToUserObjectMapForObjectType(String objectType)
    {
        Map<NameIDType, Object> result = new HashMap<NameIDType, Object>();
        if(persistedData == null)
            return result;

        List<PersistedData> list = persistedData.get(objectType);
        for (PersistedData persistedData : list)
            result.put(persistedData.getNameIDType(), persistedData.getUserObject());

        return result;
    }

    public Map<String, Map<NameIDType, PersistedData>> getPersistedDataMap()
    {
        Map<String, Map<NameIDType, PersistedData>> result = new HashMap<>();

        if(persistedData == null)
            return result;

        for (Map.Entry<String, List<PersistedData>> entry : persistedData.entrySet())
        {
            String objectType = entry.getKey();
            List<PersistedData> value = entry.getValue();

            Map<NameIDType, PersistedData> map = result.get(objectType);
            if(map == null)
            {
                map = new HashMap<>();
                result.put(objectType, map);
            }

            for (PersistedData persistedData : value)
            {
                map.put(persistedData.getNameIDType(), persistedData);
            }
        }

        return result;
    }

}
