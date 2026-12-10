package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Singleton;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.Objects;

@Singleton
public class ExecutedByJsonMapperBuilderCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        builder.addModule(new ExecutedBySimpleModule());
    }

    private static final class ExecutedBySimpleModule extends SimpleModule {

        public ExecutedBySimpleModule() {
            super("ExecutedBySimpleModule");
            addSerializer(ExecutedBy.class, new ExecutedBySerializer());
            addDeserializer(ExecutedBy.class, new ExecutedByDeserializer());
        }
    }
}
