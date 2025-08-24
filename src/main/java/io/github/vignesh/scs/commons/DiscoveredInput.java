package io.github.vignesh.scs.commons;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiscoveredInput {

    private Map<String, List<DiscoveredData>> discoveredData;

    public void addDiscoveredData(String objectType, DiscoveredData moData)
    {
        if(discoveredData == null)
            discoveredData = new HashMap<String, List<DiscoveredData>>();

        List<DiscoveredData> list = discoveredData.computeIfAbsent(objectType, k -> new ArrayList<>());

        list.add(moData);
    }

    public void addAllDiscoveredData(String objectType, List<DiscoveredData> moData)
    {
        if(discoveredData == null)
            discoveredData = new HashMap<String, List<DiscoveredData>>();

        List<DiscoveredData> list = discoveredData.computeIfAbsent(objectType, k -> new ArrayList<>());
        list.addAll(moData);
    }

    public List<DiscoveredData> getDiscoveredDataForObjectType(String objectType)
    {
        return discoveredData == null ? new ArrayList<DiscoveredData>() : discoveredData.get(objectType);
    }

    public Map<String, List<DiscoveredData>> getDiscoveredData()
    {
        return discoveredData == null ? new HashMap<String, List<DiscoveredData>>() : discoveredData;
    }

    public Map<NameIDType, Object> getNameIdTypeToUserObjectMapForObjectType(String objectType)
    {
        Map<NameIDType, Object> result = new HashMap<NameIDType, Object>();
        if(discoveredData == null)
            return result;

        List<DiscoveredData> list = discoveredData.get(objectType);
        for (DiscoveredData discoveredData : list)
            result.put(discoveredData.getNameIDType(), discoveredData.getUserObject());

        return result;
    }

    public Map<String, Map<NameIDType, Object>> getDiscoveredDataMap()
    {
        Map<String, Map<NameIDType, Object>> result = new HashMap<>();

        if(discoveredData == null)
            return result;

        for (Map.Entry<String, List<DiscoveredData>> entry : discoveredData.entrySet())
        {
            String key = entry.getKey();
            List<DiscoveredData> value = entry.getValue();

            Map<NameIDType, Object> map = result.computeIfAbsent(key, k -> new HashMap<>());

            for (DiscoveredData discoveredData : value)
            {
                map.put(discoveredData.getNameIDType(), discoveredData.getUserObject());
            }
        }

        return result;
    }

}
