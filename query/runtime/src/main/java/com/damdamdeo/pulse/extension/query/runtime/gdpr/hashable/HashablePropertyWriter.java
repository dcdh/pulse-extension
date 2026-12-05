package com.damdamdeo.pulse.extension.query.runtime.gdpr.hashable;

import com.damdamdeo.pulse.extension.core.hashing.Hasher;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.BeanPropertyWriter;

import java.util.Objects;

public final class HashablePropertyWriter extends BeanPropertyWriter {

    private final Hasher hasher;

    public HashablePropertyWriter(final BeanPropertyWriter base, final Hasher hasher) {
        super(base);
        this.hasher = Objects.requireNonNull(hasher);
    }

    @Override
    public void serializeAsProperty(final Object bean,
                                    final JsonGenerator gen,
                                    final SerializationContext context) throws Exception {
        final Object hashable = get(bean);
        if (hashable == null) {
            return;
        }
        gen.writeStringProperty(getName() + "_hash", hasher.hash(hashable.toString()));
    }
}
