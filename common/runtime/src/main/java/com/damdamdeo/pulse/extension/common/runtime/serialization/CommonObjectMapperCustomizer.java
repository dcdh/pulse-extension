package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.mixin.MixinAwareModule;
import com.damdamdeo.pulse.extension.core.AggregateRootType;
import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.LastAggregateVersion;
import com.damdamdeo.pulse.extension.core.SequenceNumber;
import com.damdamdeo.pulse.extension.core.consumer.CurrentVersionInConsumption;
import com.damdamdeo.pulse.extension.core.consumer.FromApplication;
import com.damdamdeo.pulse.extension.core.consumer.Purpose;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.event.EventType;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.event.StoredAt;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.quarkus.arc.All;
import io.quarkus.arc.Unremovable;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Singleton;
import tools.jackson.databind.*;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.deser.Deserializers;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.List;
import java.util.Objects;

@Singleton
@Unremovable
public final class CommonObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    private final List<SerializerDeserializer<?>> domainSerializerDeserializers;

    public CommonObjectMapperCustomizer(@All final List<SerializerDeserializer<?>> domainSerializerDeserializers) {
        this.domainSerializerDeserializers = Objects.requireNonNull(domainSerializerDeserializers);
    }

    @Override
    public void customize(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        internal(builder, domainSerializerDeserializers);
    }

    public static ObjectMapper internal(final JsonMapper.Builder builder,
                                        final List<SerializerDeserializer<?>> domainSerializerDeserializers) {
        Objects.requireNonNull(builder);
        Objects.requireNonNull(domainSerializerDeserializers);
        builder.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .changeDefaultPropertyInclusion(inclusion -> inclusion
                        .withValueInclusion(JsonInclude.Include.ALWAYS)
                        .withContentInclusion(JsonInclude.Include.ALWAYS))
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .addModule(new CustomSimpleModule(domainSerializerDeserializers));
        return builder.build();
    }

    private static final class CustomSimpleModule extends MixinAwareModule {

        public CustomSimpleModule(final List<SerializerDeserializer<?>> domainSerializerDeserializers) {
            super("CustomSimpleModule");
            addSerializer(SequenceNumber.class, new SequenceNumberSerializer());
            addDeserializer(SequenceNumber.class, new SequenceNumberDeserializer());
            addSerializer(OwnedBy.class, new OwnedBySerializer());
            addDeserializer(OwnedBy.class, new OwnedByDeserializer());
            addSerializer(BelongsTo.class, new BelongsToSerializer());
            addDeserializer(BelongsTo.class, new BelongsToDeserializer());
            addSerializer(ExecutedBy.class, new ExecutedBySerializer());
            addDeserializer(ExecutedBy.class, new ExecutedByDeserializer());
            addSerializer(StoredAt.class, new StoredAtSerializer());
            addDeserializer(StoredAt.class, new StoredAtDeserializer());
            addSerializer(EventType.class, new EventTypeSerializer());
            addDeserializer(EventType.class, new EventTypeDeserializer());
            addSerializer(ExecutedByEncoded.class, new ExecutedByEncodedSerializer());
            addDeserializer(ExecutedByEncoded.class, new ExecutedByEncodedDeserializer());
            addSerializer(Encrypted.ByteArrayEncrypted.class, new EncryptedByteArraySerializer());
            addSerializer(LastAggregateVersion.class, new LastAggregateVersionSerializer());
            addSerializer(FromApplication.class, new FromApplicationSerializer());
            addSerializer(AggregateRootType.class, new AggregateRootTypeSerializer());
            addSerializer(Purpose.class, new PurposeSerializer());
            addSerializer(CurrentVersionInConsumption.class, new CurrentVersionInConsumptionSerializer());
            domainSerializerDeserializers.forEach(domainSerializerDeserializer ->
                    domainSerializerDeserializer.registerWith(this));
        }

        @Override
        public void setupModule(final SetupContext context) {
            super.setupModule(context);
            context.addDeserializers(new Deserializers.Base() {

                @Override
                public boolean hasDeserializerFor(final DeserializationConfig config, final Class<?> valueType) {
                    return Encrypted.class.equals(valueType);
                }

                @Override
                public ValueDeserializer<?> findBeanDeserializer(final JavaType type,
                                                                 final DeserializationConfig config,
                                                                 final BeanDescription.Supplier beanDescription) {

                    if (type.hasRawClass(Encrypted.class)
                            && type.containedTypeCount() == 1
                            && type.containedType(0).hasRawClass(byte[].class)) {
                        return new EncryptedByteArrayDeserializer();
                    }

                    return null;
                }
            });
        }
    }
}
