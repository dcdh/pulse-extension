package com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.serializer;

import com.damdamdeo.pulse.extension.core.encryption.EncryptionService;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.Sensitive;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.introspect.AnnotatedMember;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EncryptableSerializerModifier extends ValueSerializerModifier {

    private final PulseQueryConfig pulseQueryConfig;
    private final EncryptionService encryptionService;

    public EncryptableSerializerModifier(final PulseQueryConfig pulseQueryConfig,
                                         final EncryptionService encryptionService) {
        this.pulseQueryConfig = Objects.requireNonNull(pulseQueryConfig);
        this.encryptionService = Objects.requireNonNull(encryptionService);
    }

    @Override
    public List<BeanPropertyWriter> changeProperties(final SerializationConfig config,
                                                     final BeanDescription.Supplier beanDesc,
                                                     final List<BeanPropertyWriter> beanProperties) {
        final List<BeanPropertyWriter> result = new ArrayList<>();
        for (final BeanPropertyWriter writer : beanProperties) {
            final AnnotatedMember member = writer.getMember();
            final Sensitive sensitive = member.getAnnotation(Sensitive.class);
            if (sensitive != null) {
                result.add(new EncryptablePropertyWriter(writer, pulseQueryConfig, encryptionService));
            } else {
                result.add(writer);
            }
        }
        return result;
    }
}
