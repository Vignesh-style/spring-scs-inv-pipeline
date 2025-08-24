package io.github.vignesh.scs.x.usage.sample;

import io.github.vignesh.scs.commons.*;
import io.github.vignesh.scs.reconciler.DefaultReconciler;

import java.util.ArrayList;
import java.util.List;

//@Component("SampleInventoryDataReconciler")
public class SampleInventoryDataReconciler extends DefaultReconciler
{


    @Override
    public DiscoveredInput getDiscoveredInput()
    {

        List<NameIDType> discoveredData = new ArrayList<>();

        for (int i = 0; i < 5; i++){
            NameIDType nit = new NameIDType();
            nit.setId((long) i);
            nit.setName("non-telecom-object-name" + i);
            nit.setType("NON-TELECOM");
            discoveredData.add(nit);
        }

        DiscoveredInput discoveredInput = new DiscoveredInput();
        discoveredData.forEach(data -> discoveredInput.addDiscoveredData("NON-TELECOM", new DiscoveredData(data, data)));

        return discoveredInput;
    }

    @Override
    public PersistedInput getPersistedInput()
    {
        return new PersistedInput();
    }

}
