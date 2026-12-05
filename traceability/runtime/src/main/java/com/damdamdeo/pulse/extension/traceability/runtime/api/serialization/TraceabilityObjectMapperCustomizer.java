package com.damdamdeo.pulse.extension.traceability.runtime.api.serialization;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateVersion;
import com.damdamdeo.pulse.extension.core.event.EventType;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByHashed;
import com.damdamdeo.pulse.extension.core.traceability.CorrelationId;
import com.damdamdeo.pulse.extension.core.traceability.ExecutedAt;
import com.damdamdeo.pulse.extension.core.traceability.From;
import com.damdamdeo.pulse.extension.core.traceability.TraceId;
import com.damdamdeo.pulse.extension.core.traceability.nboftimes.*;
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

import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.ANY;
import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.NONE;

@Singleton
@Unremovable
public class TraceabilityObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        customizeObjectMapper(builder);
    }

    public static ObjectMapper customizeObjectMapper(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        return builder
                .changeDefaultVisibility(visibility -> visibility
                        .withFieldVisibility(ANY)
                        .withGetterVisibility(NONE)
                        .withSetterVisibility(NONE)
                        .withIsGetterVisibility(NONE))
                .changeDefaultPropertyInclusion(inclusion -> inclusion
                        .withValueInclusion(JsonInclude.Include.ALWAYS)
                        .withContentInclusion(JsonInclude.Include.ALWAYS))
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .addModule(new TraceabilitySimpleModule())
                .build();
    }

    private static final class TraceabilitySimpleModule extends SimpleModule {

        public TraceabilitySimpleModule() {
            super("TraceabilitySimpleModule");
            addSerializer(Identifiable.class, new IdentifiableSerializer());
            addSerializer(AggregateId.class, new AggregateIdSerializer());
            addSerializer(ExecutedByHashed.class, new ExecutedByHashedSerializer());
            addSerializer(ExecutedBy.class, new ExecutedBySerializer());
            addSerializer(From.class, new FromSerializer());
            addSerializer(ExecutedAt.class, new ExecutedAtSerializer());
            addSerializer(TraceId.class, new TraceIdSerializer());
            addSerializer(CorrelationId.class, new CorrelationIdSerializer());
            addSerializer(NbOfTimes.class, new NbOfTimesSerializer());
            addSerializer(AggregateVersion.class, new AggregateVersionSerializer());
            addSerializer(EventType.class, new EventTypeSerializer());
            addSerializer(CommandBusinessFailedNbOfTimes.class, new CommandBusinessFailedNbOfTimesSerializer());
            addSerializer(CommandNbOfTimes.class, new CommandNbOfTimesSerializer());
            addSerializer(CommandUnauthorizedNbOfTimes.class, new CommandUnauthorizedNbOfTimesSerializer());
            addSerializer(QueryNbOfTimes.class, new QueryNbOfTimesSerializer());
            addSerializer(QueryUnauthorizedNbOfTimes.class, new QueryUnauthorizedNbOfTimesSerializer());
            addSerializer(TraceabilityNbOfTimes.class, new TraceabilityNbOfTimesSerializer());
        }
    }
}
