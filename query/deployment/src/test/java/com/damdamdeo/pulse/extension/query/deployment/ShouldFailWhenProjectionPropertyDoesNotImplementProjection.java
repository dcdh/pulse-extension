package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.query.Projection;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.spec.Checker;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.spi.DeploymentException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ShouldFailWhenProjectionPropertyDoesNotImplementProjection {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties")
            .assertException(throwable -> assertThat(throwable)
                    .isExactlyInstanceOf(DeploymentException.class)
                    .hasMessage("Found 2 deployment problems: \n" +
                            "[1] Invalid projection property 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenProjectionPropertyDoesNotImplementProjection$TodoProjection.checklist'. Type 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenProjectionPropertyDoesNotImplementProjection$TodoChecklistProjection' must be a record or implement Projection or AggregateId or ExecutedBy.\n" +
                            "[2] Invalid projection property 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenProjectionPropertyDoesNotImplementProjection$TodoProjection.checklists'. Type 'com.damdamdeo.pulse.extension.query.deployment.ShouldFailWhenProjectionPropertyDoesNotImplementProjection$TodoChecklistProjection' must be a record or implement Projection or AggregateId or ExecutedBy."));

    public record TodoProjection(ProjectionId<TodoId> todoId,
                                 String description,
                                 Status status,
                                 Boolean important,
                                 TodoChecklistProjection checklist,
                                 List<TodoChecklistProjection> checklists) implements Projection<TodoId, TodoCheckable> {

        @Override
        public List<Checker<TodoCheckable>> checkers() {
            return List.of();
        }

        @Override
        public TodoCheckable checkable() {
            return null;
        }

        @Override
        public ProjectionId<TodoId> id() {
            throw new IllegalStateException("Should not be called");
        }
    }

    public static final class TodoChecklistProjection {

        private final TodoChecklistId todoChecklistId;

        private final String description;

        public TodoChecklistProjection(final TodoChecklistId todoChecklistId, final String description) {
            this.todoChecklistId = todoChecklistId;
            this.description = description;
        }
    }

    @Test
    void test() {
        Assertions.fail("Startup should have failed");
    }
}
