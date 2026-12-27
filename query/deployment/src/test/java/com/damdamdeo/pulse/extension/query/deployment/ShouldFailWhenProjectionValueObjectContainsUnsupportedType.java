package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.ViewId;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.spi.DeploymentException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ShouldFailWhenViewValueObjectContainsUnsupportedType {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(archive -> archive.addClasses(TestView.class, ValueObject.class, Unsupported.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties")
            .assertException(throwable -> {
                final DeploymentException exception = Assertions.assertInstanceOf(
                        DeploymentException.class, throwable);
                Assertions.assertAll(
                        () -> assertTrue(exception.getMessage().contains("TestView.value.child'")),
                        () -> assertTrue(exception.getMessage().contains("TestView.values.child'")),
                        () -> assertTrue(exception.getMessage().contains("TestView.array[].child'")));
            });

    public record TestView(ViewId<TodoId> id,
                           ValueObject value,
                           List<ValueObject> values,
                           ValueObject[] array) implements View<TodoId> {
        @Override
        public List<String> actions() {
            return List.of();
        }
    }

    public record ValueObject(Unsupported child) {
    }

    public static final class Unsupported {
    }

    @Test
    void shouldRejectUnsupportedTypeInsideRecordValueObject() {
        fail("Startup should have failed");
    }
}
