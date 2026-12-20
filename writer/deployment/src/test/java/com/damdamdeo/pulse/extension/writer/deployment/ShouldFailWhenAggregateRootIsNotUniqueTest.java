package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import io.quarkus.test.QuarkusExtensionTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;

class ShouldFailWhenAggregateRootIsNotUniqueTest extends AbstractWriterTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties")
            .assertException(throwable -> assertThat(throwable)
                    .hasNoSuppressedExceptions()
                    .rootCause()
                    .hasMessage("AggregateRoot 'Todo' declared more than once '2'")
                    .hasNoSuppressedExceptions());

    @Test
    void test() {
        Assertions.fail("Startup should have failed");
    }

    public static class PackageOne {

        public static final class Todo extends AggregateRoot<TodoId, TodoCheckable> {

            public Todo(final TodoId id) {
                super(id);
            }

            @Override
            public Behavior<TodoId, TodoCheckable> behavior(final Behavior.BehaviorBuilder<TodoId, TodoCheckable> behaviorBuilder) {
                throw new IllegalStateException("Should not be called");
            }

            @Override
            public BelongsTo belongsTo() {
                throw new IllegalStateException("Should not be called !");
            }

            @Override
            public OwnedBy ownedBy() {
                throw new IllegalStateException("Should not be called !");
            }
        }
    }

    public static class PackageTwo {

        public static final class Todo extends AggregateRoot<TodoId, TodoCheckable> {

            Todo(final TodoId id) {
                super(id);
            }

            @Override
            public Behavior<TodoId, TodoCheckable> behavior(final Behavior.BehaviorBuilder<TodoId, TodoCheckable> behaviorBuilder) {
                throw new IllegalStateException("Should not be called");
            }

            @Override
            public BelongsTo belongsTo() {
                throw new IllegalStateException("Should not be called !");
            }

            @Override
            public OwnedBy ownedBy() {
                throw new IllegalStateException("Should not be called !");
            }
        }
    }
}
