package com.damdamdeo.pulse.extension.common.deployment.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.SerializerDeserializer;
import com.damdamdeo.pulse.extension.core.command.TodoItem;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.ser.std.StdSerializer;

import static org.assertj.core.api.Assertions.assertThat;

class SerializationRegistrationTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withConfigurationResource("application.properties");

    static class CustomSerializerDeserializer extends SerializerDeserializer<TodoItem> {

        @Override
        protected StdSerializer<TodoItem> serializer() {
            throw new UnsupportedOperationException("Should not be called");
        }

        @Override
        protected StdDeserializer<TodoItem> deserializer() {
            throw new UnsupportedOperationException("Should not be called");
        }

        @Override
        protected Class<TodoItem> clazz() {
            throw new UnsupportedOperationException("Should not be called");
        }
    }

    @Inject
    Instance<CustomSerializerDeserializer> customSerializerDeserializerInstance;

    @Test
    void shouldBeResolvable() {
        assertThat(customSerializerDeserializerInstance.isResolvable()).isTrue();
    }
}
