package com.damdamdeo.pulse.extension.obfuscator.runtime.annotation;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.obfuscator.Obfuscator;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.BeanPropertyWriter;

import java.util.Objects;

public class ObfuscatedBeanPropertyWriter extends BeanPropertyWriter {

    private final BeanPropertyWriter delegate;
    private final Obfuscator obfuscator;

    public ObfuscatedBeanPropertyWriter(final BeanPropertyWriter delegate,
                                        final Obfuscator obfuscator) {
        super(delegate);
        this.delegate = Objects.requireNonNull(delegate);
        this.obfuscator = Objects.requireNonNull(obfuscator);
    }

    @Override
    public void serializeAsProperty(final Object bean,
                                    final JsonGenerator gen,
                                    final SerializationContext context) throws Exception {
        final Object value = delegate.get(bean);
        if (value instanceof String stringValue) {
            gen.writeName(delegate.getName());
            gen.writeString(obfuscator.obfuscate(stringValue));
            return;
        } else if (value instanceof AggregateId aggregateId) {
            gen.writeName(delegate.getName());
            gen.writeString(obfuscator.obfuscate(aggregateId.id()));
            return;
        }
        delegate.serializeAsProperty(bean, gen, context);
    }
}
