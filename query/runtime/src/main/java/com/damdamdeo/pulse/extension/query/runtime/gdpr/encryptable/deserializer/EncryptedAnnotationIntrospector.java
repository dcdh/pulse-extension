package com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.deserializer;

import com.damdamdeo.pulse.extension.core.encryption.DecryptionService;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.Sensitive;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.serializer.EncryptablePropertyWriter;
import tools.jackson.databind.PropertyName;
import tools.jackson.databind.cfg.MapperConfig;
import tools.jackson.databind.introspect.Annotated;
import tools.jackson.databind.introspect.JacksonAnnotationIntrospector;

import java.util.Objects;

public final class EncryptedAnnotationIntrospector extends JacksonAnnotationIntrospector {

    private final PulseQueryConfig pulseQueryConfig;
    private final DecryptionService decryptionService;

    public EncryptedAnnotationIntrospector(final PulseQueryConfig pulseQueryConfig,
                                           final DecryptionService decryptionService) {
        this.pulseQueryConfig = Objects.requireNonNull(pulseQueryConfig);
        this.decryptionService = Objects.requireNonNull(decryptionService);
    }

    @Override
    public PropertyName findNameForDeserialization(final MapperConfig<?> config, final Annotated annotated) {
        if (annotated.hasAnnotation(Sensitive.class)) {
            return new PropertyName(annotated.getName() + EncryptablePropertyWriter.ENCRYPTED_FIELD_SUFFIX);
        }
        return super.findNameForDeserialization(config, annotated);
    }

    @Override
    public Object findDeserializer(final MapperConfig<?> config, final Annotated annotated) {
        if (annotated.hasAnnotation(Sensitive.class)) {
            return new EncryptedDeserializer(pulseQueryConfig, decryptionService);
        }
        return super.findDeserializer(config, annotated);
    }
}
