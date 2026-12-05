package com.damdamdeo.pulse.extension.obfuscator.runtime;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.obfuscator.Obfuscator;
import com.damdamdeo.pulse.extension.obfuscator.runtime.annotation.ObfuscationBeanSerializerModifier;
import io.quarkus.arc.Unremovable;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.Objects;

@Singleton
@Unremovable
public class ObfuscatorObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    @Inject
    Obfuscator obfuscator;

    @Override
    public void customize(final JsonMapper.Builder builder) {
        customizeObjectMapper(builder, obfuscator);
    }

    public static void customizeObjectMapper(final JsonMapper.Builder builder, final Obfuscator obfuscator) {
        Objects.requireNonNull(builder);
        Objects.requireNonNull(obfuscator);
        builder.addModule(new ObfuscatorSimpleModule(obfuscator));
    }

    private static final class ObfuscatorSimpleModule extends SimpleModule {

        public ObfuscatorSimpleModule(final Obfuscator obfuscator) {
            super("ObfuscatorSimpleModule");
            addSerializer(AggregateId.class, new AggregateIdObfuscatorSerializer(obfuscator));
            setSerializerModifier(new ObfuscationBeanSerializerModifier(obfuscator));
        }
    }
}
