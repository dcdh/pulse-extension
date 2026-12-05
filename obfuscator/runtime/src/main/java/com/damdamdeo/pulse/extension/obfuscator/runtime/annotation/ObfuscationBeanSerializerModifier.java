package com.damdamdeo.pulse.extension.obfuscator.runtime.annotation;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.obfuscator.Obfuscator;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ObfuscationBeanSerializerModifier extends ValueSerializerModifier {

    private final Obfuscator obfuscator;

    public ObfuscationBeanSerializerModifier(final Obfuscator obfuscator) {
        this.obfuscator = Objects.requireNonNull(obfuscator);
    }

    @Override
    public List<BeanPropertyWriter> changeProperties(final SerializationConfig config,
                                                     final BeanDescription.Supplier beanDesc,
                                                     final List<BeanPropertyWriter> beanProperties) {
        final List<BeanPropertyWriter> result = new ArrayList<>();
        for (final BeanPropertyWriter writer : beanProperties) {
            if (writer.getAnnotation(Obfuscate.class) != null
                    && (writer.getType().getRawClass() == String.class || writer.getType().isTypeOrSubTypeOf(AggregateId.class))) {
                result.add(new ObfuscatedBeanPropertyWriter(writer, obfuscator));
            } else {
                result.add(writer);
            }
        }
        return result;
    }
}
