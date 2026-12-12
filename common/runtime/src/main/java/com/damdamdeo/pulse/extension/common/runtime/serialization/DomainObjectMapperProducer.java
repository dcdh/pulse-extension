package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.mixin.MixinAwareModule;
import com.damdamdeo.pulse.extension.core.AggregateVersion;
import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.SequenceNumber;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.quarkus.arc.All;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.List;
import java.util.Objects;

import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.ANY;
import static com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility.NONE;

// In common because used by writer AND query test modules
@Singleton
@Unremovable
public final class DomainObjectMapperProducer {

    @Produces
    @Domain
    public ObjectMapper produceBusinessMapper(@All List<DomainObjectMapperCustomizer> customizers,
                                              @All List<SerializerDeserializer<?>> serializerDeserializers) {
        final JsonMapper.Builder builder = JsonMapper.builder();
        customizers.forEach(customizer -> customizer.customize(builder));
        return customizeObjectMapper(builder, serializerDeserializers);
    }

    public static ObjectMapper customizeObjectMapper(final JsonMapper.Builder builder,
                                                     final List<SerializerDeserializer<?>> domainSerializerDeserializers) {
        Objects.requireNonNull(builder);
        Objects.requireNonNull(domainSerializerDeserializers);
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
                .addModule(new BusinessJacksonModule(domainSerializerDeserializers))
                .addModule(new AggregateRootJacksonModule())
                .build();
    }

    private static final class BusinessJacksonModule extends MixinAwareModule {

        public BusinessJacksonModule(final List<SerializerDeserializer<?>> domainSerializerDeserializers) {
            super("BusinessJacksonModule");
            addSerializer(AggregateVersion.class, new AggregateVersionSerializer());
            addDeserializer(AggregateVersion.class, new AggregateVersionDeserializer());
            addSerializer(SequenceNumber.class, new SequenceNumberSerializer());
            addDeserializer(SequenceNumber.class, new SequenceNumberDeserializer());
            addSerializer(OwnedBy.class, new OwnedBySerializer());
            addDeserializer(OwnedBy.class, new OwnedByDeserializer());
            addSerializer(BelongsTo.class, new BelongsToSerializer());
            addDeserializer(BelongsTo.class, new BelongsToDeserializer());
            addSerializer(ExecutedBy.class, new ExecutedBySerializer());
            addDeserializer(ExecutedBy.class, new ExecutedByDeserializer());
            domainSerializerDeserializers.forEach(domainSerializerDeserializer ->
                    domainSerializerDeserializer.registerWith(this));
        }
    }

    private static final class AggregateRootJacksonModule extends SimpleModule {

        public AggregateRootJacksonModule() {
            super("AggregateRootJacksonModule");
        }

        @Override
        public void setupModule(final SetupContext context) {
            super.setupModule(context);

            context.insertAnnotationIntrospector(
                    new AggregateRootAnnotationIntrospector());
        }
    }
}
