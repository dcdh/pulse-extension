package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.AggregateRootType;
import com.damdamdeo.pulse.extension.core.LastAggregateVersion;
import com.damdamdeo.pulse.extension.core.consumer.CurrentVersionInConsumption;
import com.damdamdeo.pulse.extension.core.consumer.FromApplication;
import com.damdamdeo.pulse.extension.core.consumer.Purpose;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.event.EventType;
import com.damdamdeo.pulse.extension.core.event.StoredAt;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Singleton;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.Deserializers;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.Objects;

@Singleton
public final class CommonObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        builder.addModule(new CommonSimpleModule());
    }

    private static final class CommonSimpleModule extends SimpleModule {

        public CommonSimpleModule() {
            super("CommonSimpleModule");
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
