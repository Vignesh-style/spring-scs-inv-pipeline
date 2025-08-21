package io.github.vignesh.scs.online;

import io.github.vignesh.scs.commons.BuilderStreamInput;
import io.github.vignesh.scs.commons.DataBuilderStreamObject;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MasterOnlineService {

    private final StreamBridge streamBridge;

    public MasterOnlineService(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void submitInput(BuilderStreamInput builderStreamInput, List<DataBuilderConfig> builderInformation)
    {
        for (DataBuilderConfig bI : builderInformation){
            DataBuilderStreamObject downStreamPayLoad = new DataBuilderStreamObject(builderStreamInput, false, bI);
            streamBridge.send("onlineSender-out-0", MessageBuilder.withPayload(downStreamPayLoad)
                    .build());
        }
    }

}
