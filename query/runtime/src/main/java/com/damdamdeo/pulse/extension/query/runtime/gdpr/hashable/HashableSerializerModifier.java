package com.damdamdeo.pulse.extension.query.runtime.gdpr.hashable;

import com.damdamdeo.pulse.extension.core.hashing.Hasher;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.Sensitive;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.introspect.AnnotatedMember;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class HashableSerializerModifier extends ValueSerializerModifier {

    private final Hasher hasher;

    public HashableSerializerModifier(final Hasher hasher) {
        this.hasher = Objects.requireNonNull(hasher);
    }

    @Override
    public List<BeanPropertyWriter> changeProperties(final SerializationConfig config,
                                                     final BeanDescription.Supplier beanDesc,
                                                     final List<BeanPropertyWriter> beanProperties) {
        final List<BeanPropertyWriter> result = new ArrayList<>();
        for (final BeanPropertyWriter writer : beanProperties) {
            final AnnotatedMember member = writer.getMember();
            final Sensitive sensitive = member.getAnnotation(Sensitive.class);
            if (sensitive != null && Sensitive.Mode.ENCRYPT_AND_SEARCH_BY_HASH.equals(sensitive.value())) {
                result.add(new HashablePropertyWriter(writer, hasher));
                result.add(writer);
            } else {
                result.add(writer);
            }
        }
        return result;
    }
}
