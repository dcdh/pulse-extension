package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.SequenceNumber;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.quarkus.arc.Unremovable;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Singleton;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.Objects;

@Singleton
@Unremovable
public final class PulseObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        internal(builder);
    }

    public static ObjectMapper internal(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        builder.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .changeDefaultPropertyInclusion(inclusion -> inclusion
                        .withValueInclusion(JsonInclude.Include.ALWAYS)
                        .withContentInclusion(JsonInclude.Include.ALWAYS))
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .addModule(new CustomSimpleModule());
        return builder.build();
    }

    private static final class CustomSimpleModule extends SimpleModule {

        public CustomSimpleModule() {
            super("CustomSimpleModule");
            addSerializer(SequenceNumber.class, new SequenceNumberSerializer());
            addDeserializer(SequenceNumber.class, new SequenceNumberDeserializer());
            addSerializer(OwnedBy.class, new OwnedBySerializer());
            addDeserializer(OwnedBy.class, new OwnedByDeserializer());
            addSerializer(BelongsTo.class, new BelongsToSerializer());
            addDeserializer(BelongsTo.class, new BelongsToDeserializer());
        }
    }
}
