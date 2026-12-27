package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.*;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.spi.DeploymentException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ShouldFailWhenViewPropertyDoesNotImplementView {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties")
            .assertException(throwable -> assertThat(throwable)
                    .isExactlyInstanceOf(DeploymentException.class)
                    .hasMessage("Found 2 deployment problems: \n" +
                            "[1] Invalid view property 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenViewPropertyDoesNotImplementView$TodoView.checklist'. Type 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenViewPropertyDoesNotImplementView$TodoChecklistView' must be an interface, a record or implement View or AggregateId or ExecutedBy.\n" +
                            "[2] Invalid view property 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenViewPropertyDoesNotImplementView$TodoView.checklists'. Type 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenViewPropertyDoesNotImplementView$TodoChecklistView' must be an interface, a record or implement View or AggregateId or ExecutedBy."));

    public record TodoView(ViewId<TodoId> todoId,
                           String description,
                           Status status,
                           Boolean important,
                           TodoChecklistView checklist,
                           List<TodoChecklistView> checklists) implements View<TodoId> {

        @Override
        public ViewId<TodoId> id() {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public List<String> actions() {
            return List.of();
        }
    }

    public static final class TodoChecklistView {

        private final TodoChecklistId todoChecklistId;

        private final String description;

        public TodoChecklistView(final TodoChecklistId todoChecklistId, final String description) {
            this.todoChecklistId = todoChecklistId;
            this.description = description;
        }
    }

    @Test
    void test() {
        Assertions.fail("Startup should have failed");
    }
}
