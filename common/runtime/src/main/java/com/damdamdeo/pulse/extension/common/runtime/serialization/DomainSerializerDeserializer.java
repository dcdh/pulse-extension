package com.damdamdeo.pulse.extension.common.runtime.serialization;

import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public abstract class DomainSerializerDeserializer<T> {

    public void registerWith(final SimpleModule simpleModule) {
        Objects.requireNonNull(simpleModule);
        simpleModule.addSerializer(serializer());
        simpleModule.addDeserializer(clazz(), deserializer());
    }

    abstract protected StdSerializer<T> serializer();

    abstract protected StdDeserializer<T> deserializer();

    abstract protected Class<T> clazz();
}
