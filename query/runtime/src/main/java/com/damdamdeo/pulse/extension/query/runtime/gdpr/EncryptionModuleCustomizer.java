package com.damdamdeo.pulse.extension.query.runtime.gdpr;

import com.damdamdeo.pulse.extension.core.encryption.DecryptionService;
import com.damdamdeo.pulse.extension.core.encryption.EncryptionService;
import com.damdamdeo.pulse.extension.core.hashing.Hasher;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.deserializer.EncryptedAnnotationIntrospector;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.serializer.EncryptableSerializerModifier;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.hashable.HashableSerializerModifier;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.enterprise.context.ApplicationScoped;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.Objects;

@ApplicationScoped
public class EncryptionModuleCustomizer implements JsonMapperBuilderCustomizer {

    private final PulseQueryConfig pulseQueryConfig;
    private final EncryptionService encryptionService;
    private final DecryptionService decryptionService;
    private final Hasher hasher;

    public EncryptionModuleCustomizer(final Hasher hasher,
                                      final PulseQueryConfig pulseQueryConfig,
                                      final EncryptionService encryptionService,
                                      final DecryptionService decryptionService) {
        this.hasher = Objects.requireNonNull(hasher);
        this.pulseQueryConfig = Objects.requireNonNull(pulseQueryConfig);
        this.encryptionService = Objects.requireNonNull(encryptionService);
        this.decryptionService = Objects.requireNonNull(decryptionService);
    }

    @Override
    public void customize(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        // Jackson prepends modifiers, so encryption must be registered after hashing.
        builder.addModule(new HashableSimpleModule(hasher))
                .addModule(new EncryptionSimpleModule(pulseQueryConfig, encryptionService, decryptionService));
    }

    private static final class EncryptionSimpleModule extends SimpleModule {

        private final PulseQueryConfig pulseQueryConfig;
        private final DecryptionService decryptionService;

        public EncryptionSimpleModule(final PulseQueryConfig pulseQueryConfig,
                                      final EncryptionService encryptionService,
                                      final DecryptionService decryptionService) {
            super("EncryptionSimpleModule");
            this.pulseQueryConfig = Objects.requireNonNull(pulseQueryConfig);
            this.decryptionService = Objects.requireNonNull(decryptionService);
            setSerializerModifier(new EncryptableSerializerModifier(pulseQueryConfig, encryptionService));
        }

        @Override
        public void setupModule(final SetupContext context) {
            super.setupModule(context);

            context.insertAnnotationIntrospector(
                    new EncryptedAnnotationIntrospector(pulseQueryConfig, decryptionService));
        }
    }

    private static final class HashableSimpleModule extends SimpleModule {

        public HashableSimpleModule(final Hasher hasher) {
            super("HashableSimpleModule");
            setSerializerModifier(new HashableSerializerModifier(hasher));
        }
    }
}
