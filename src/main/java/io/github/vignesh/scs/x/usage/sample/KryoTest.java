package io.github.vignesh.scs.x.usage.sample;

import io.github.vignesh.scs.commons.BuilderStreamInput;
import io.github.vignesh.scs.commons.DataBuilderStreamObject;
import io.github.vignesh.scs.commons.OperationType;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.kryo.KryoDeserializer;
import io.github.vignesh.scs.kryo.KryoSerializer;

public class KryoTest {

    public void test() {

        KryoSerializer<Object> serializer = new KryoSerializer<>();
        KryoDeserializer<Object> deserializer = new KryoDeserializer<>();

        BuilderStreamInput input = new BuilderStreamInput(OperationType.ADD, 1);
        DataBuilderConfig cfg = new DataBuilderConfig();

        DataBuilderStreamObject original = new DataBuilderStreamObject(input, false, cfg);

        byte[] bytes = serializer.serialize("test-topic", original);

        DataBuilderStreamObject copy = (DataBuilderStreamObject) deserializer.deserialize("test-topic", bytes);

        System.out.println("Original: " + original);
        System.out.println("Deserialized: " + copy);

        serializer.close();
        deserializer.close();
    }
}
