package com.damdamdeo.pulse.extension.common.runtime.serialization.mixin;

import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.module.SimpleDeserializers;

public final class MixinAwareDeserializers extends SimpleDeserializers {

    @Override
    public ValueDeserializer<?> findBeanDeserializer(final JavaType type,
                                                     final DeserializationConfig config,
                                                     final BeanDescription.Supplier beanDescRef) {
        if (config.findMixInClassFor(type.getRawClass()) != null) {
            return null;
        }
        return super.findBeanDeserializer(type, config, beanDescRef);
    }

    @Override
    public boolean hasDeserializerFor(final DeserializationConfig config, final Class<?> valueType) {
        return config.findMixInClassFor(valueType) == null
                && super.hasDeserializerFor(config, valueType);
    }
}
