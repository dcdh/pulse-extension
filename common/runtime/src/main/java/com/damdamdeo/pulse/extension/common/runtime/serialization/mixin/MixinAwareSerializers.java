package com.damdamdeo.pulse.extension.common.runtime.serialization.mixin;

import com.fasterxml.jackson.annotation.JsonFormat;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleSerializers;

public final class MixinAwareSerializers extends SimpleSerializers {

    @Override
    public ValueSerializer<?> findSerializer(final SerializationConfig config,
                                             final JavaType type,
                                             final BeanDescription.Supplier beanDescRef,
                                             final JsonFormat.Value formatOverrides) {
        if (config.findMixInClassFor(type.getRawClass()) != null) {
            return null;
        }
        return super.findSerializer(config, type, beanDescRef, formatOverrides);
    }
}
