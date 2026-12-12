package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.mixin.MixinAwareModule;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public abstract class SerializerDeserializer<T> {

    public void registerWith(final MixinAwareModule mixinAwareModule) {
        Objects.requireNonNull(mixinAwareModule);
        mixinAwareModule.addSerializer(serializer());
        mixinAwareModule.addDeserializer(clazz(), deserializer());
    }

    abstract protected StdSerializer<T> serializer();

    abstract protected StdDeserializer<T> deserializer();

    abstract protected Class<T> clazz();
}
