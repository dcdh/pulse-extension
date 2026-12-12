package com.damdamdeo.pulse.extension.common.runtime.serialization.mixin;

import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class MixinAwareModuleTest {

    record SampleObject(SampleProperty sampleProperty) {
        SampleObject {
            Objects.requireNonNull(sampleProperty);
        }
    }

    record SampleProperty(String name) {
        SampleProperty {
            Objects.requireNonNull(name);
        }
    }

    class SamplePropertyMixin {
        String name;
    }

    class SamplePropertyStdSerializer extends StdSerializer<SampleProperty> {

        SamplePropertyStdSerializer() {
            super(SampleProperty.class);
        }

        @Override
        public void serialize(final SampleProperty value, final JsonGenerator gen, final SerializationContext ctxt) throws JacksonException {
            Objects.requireNonNull(value);
            Objects.requireNonNull(gen);
            Objects.requireNonNull(ctxt);
            gen.writeString(value.name);
        }
    }

    class SamplePropertyStdDeserializer extends StdDeserializer<SampleProperty> {

        SamplePropertyStdDeserializer() {
            super(SampleProperty.class);
        }

        @Override
        public SampleProperty deserialize(final JsonParser p, final DeserializationContext ctxt) throws JacksonException {
            Objects.requireNonNull(p);
            Objects.requireNonNull(ctxt);
            return new SampleProperty(p.getString());
        }
    }

    class SampleMixinAwareModule extends MixinAwareModule {

        SampleMixinAwareModule() {
            super();
            addSerializer(new SamplePropertyStdSerializer());
            addDeserializer(SampleProperty.class, new SamplePropertyStdDeserializer());
        }

    }

    class DefaultSimpleModule extends SimpleModule {

        public DefaultSimpleModule() {
            super("DefaultSimpleModule");
            addSerializer(new SamplePropertyStdSerializer());
            addDeserializer(SampleProperty.class, new SamplePropertyStdDeserializer());
        }
    }

    @Test
    void shouldByDefaultUseStdSerializerDeserializer() {
        // Given
        final JsonMapper mapper = JsonMapper.builder()
                .addMixIn(SampleProperty.class, SamplePropertyMixin.class)
                .addModule(new DefaultSimpleModule())
                .build();

        // When
        final String serialized = mapper.writeValueAsString(new SampleObject(new SampleProperty("nameValue")));
        final SampleObject sampleObject = mapper.readValue(serialized, SampleObject.class);

        // Then
        assertAll(
                () -> assertThat(sampleObject).isEqualTo(new SampleObject(new SampleProperty("nameValue"))),
                () -> JSONAssert.assertEquals(
                        // language=json
                        """
                                {
                                  "sampleProperty" : "nameValue"
                                }
                                """, serialized, JSONCompareMode.STRICT)
        );
    }

    @Test
    void shouldSerDerUsingStdSerializerDeserializerWhenMixinIsNotDefined() {
        // Given
        final JsonMapper mapper = JsonMapper.builder()
                .addModule(new SampleMixinAwareModule())
                .build();

        // When
        final String serialized = mapper.writeValueAsString(new SampleObject(new SampleProperty("nameValue")));
        final SampleObject sampleObject = mapper.readValue(serialized, SampleObject.class);

        // Then
        assertAll(
                () -> assertThat(sampleObject).isEqualTo(new SampleObject(new SampleProperty("nameValue"))),
                () -> JSONAssert.assertEquals(
                        // language=json
                        """
                                {
                                  "sampleProperty" : "nameValue"
                                }
                                """, serialized, JSONCompareMode.STRICT)
        );
    }

    @Test
    void shouldSerDerUsingMixinWhenMixinIsDefined() {
        // Given
        final JsonMapper mapper = JsonMapper.builder()
                .addMixIn(SampleProperty.class, SamplePropertyMixin.class)
                .addModule(new SampleMixinAwareModule())
                .build();

        // When
        final String serialized = mapper.writeValueAsString(new SampleObject(new SampleProperty("nameValue")));
        final SampleObject sampleObject = mapper.readValue(serialized, SampleObject.class);

        // Then
        assertAll(
                () -> assertThat(sampleObject).isEqualTo(new SampleObject(new SampleProperty("nameValue"))),
                () -> JSONAssert.assertEquals(
                        // language=json
                        """
                                {
                                  "sampleProperty" : {
                                    "name" : "nameValue"
                                  }
                                }
                                """, serialized, JSONCompareMode.STRICT)
        );
    }
}
