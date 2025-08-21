package io.github.vignesh.scs.utils;

import io.github.vignesh.scs.commons.EventInput;
import io.github.vignesh.scs.commons.NameIDType;

import java.util.*;

public class BuilderUtils {


    public static Map<NameIDType, Object> getNitToEventMap(List<EventInput> events)
    {
        if(BuilderUtils.nullOrEmpty(events))
            return Collections.emptyMap();

        Map<NameIDType, Object> result = new HashMap<NameIDType, Object>();
        for (EventInput eventInput : events) {
            result.put(eventInput.getNameIdType(), eventInput.getEvent());
        }
        return result;
    }

    public static <K> void diff(Set<K> set1, Set<K> set2, Set<K> onlyInFirst, Set<K> onlyInSecond, Set<K> commonElements) {
        onlyInFirst.addAll(set1);
        onlyInSecond.addAll(set2);
        commonElements.addAll(set1);
        commonElements.retainAll(onlyInSecond);
        onlyInFirst.removeAll(commonElements);
        onlyInSecond.removeAll(commonElements);
    }

    public static boolean nullOrEmpty(Collection<?> collection)
    {
        return collection == null || collection.isEmpty();
    }

    public static boolean isCollectionNullOrEmpty(Collection<?> collection)
    {
        return collection == null || collection.isEmpty();
    }

}