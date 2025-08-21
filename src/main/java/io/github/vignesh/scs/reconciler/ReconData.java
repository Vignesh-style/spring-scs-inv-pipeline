package io.github.vignesh.scs.reconciler;

import io.github.vignesh.scs.commons.EventInput;
import io.github.vignesh.scs.commons.ReconUpdateEventInput;

import java.util.ArrayList;
import java.util.List;

public class ReconData {

    List<EventInput> addList;
    List<ReconUpdateEventInput> updateList;
    List<EventInput> deleteList;


    public void addToAddList(List<EventInput> add) {
        if(addList == null)
            addList = new ArrayList<>();

        addList.addAll(add);
    }

    public void addToUpdateList(List<ReconUpdateEventInput> update) {
        if(updateList == null)
            updateList = new ArrayList<>();

        updateList.addAll(update);
    }

    public void addToDelList(List<EventInput> del) {
        if(deleteList == null)
            deleteList = new ArrayList<>();

        deleteList.addAll(del);
    }

    public List<EventInput> getAddList() {
        return addList;
    }

    public List<ReconUpdateEventInput> getUpdateList() {
        return updateList;
    }

    public List<EventInput> getDeleteList() {
        return deleteList;
    }

    public boolean isAddListEmpty()
    {
        return addList == null || addList.isEmpty();
    }

    public boolean isDeleteListEmpty()
    {
        return deleteList == null || deleteList.isEmpty();
    }

    public boolean isUpdateListEmpty()
    {
        return updateList == null || updateList.isEmpty();
    }

    public void addToAddList(EventInput add)
    {
        if(addList == null)
            addList = new ArrayList<>();

        addList.add(add);
    }

    public void addToDelList(EventInput del)
    {
        if(deleteList == null)
            deleteList = new ArrayList<>();

        deleteList.add(del);
    }

    public void addToUpdateList(ReconUpdateEventInput reconUpdateEvent)
    {
        if(updateList == null)
            updateList = new ArrayList<>();

        updateList.add(reconUpdateEvent);
    }
}

