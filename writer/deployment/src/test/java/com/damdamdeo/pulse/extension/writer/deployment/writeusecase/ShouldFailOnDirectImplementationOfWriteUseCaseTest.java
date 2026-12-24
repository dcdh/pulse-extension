package com.damdamdeo.pulse.extension.writer.deployment.writeusecase;

import com.damdamdeo.pulse.extension.core.Todo;
import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.command.CreateTodo;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;
import com.damdamdeo.pulse.extension.writer.deployment.AbstractWriterTest;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.spi.DeploymentException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ShouldFailOnDirectImplementationOfWriteUseCaseTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardWriteUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class,
                    AbstractWriterTest.InMemoryTodoRepository.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties")
            .assertException(throwable -> assertThat(throwable)
                    .isExactlyInstanceOf(DeploymentException.class)
                    .rootCause()
                    .isExactlyInstanceOf(IllegalStateException.class)
                    .hasMessage("Illegal WriteUseCase implementation: com.damdamdeo.pulse.extension.writer.deployment.writeusecase.ShouldFailOnDirectImplementationOfWriteUseCaseTest$CreateTodoWriteUseCase. WriteUseCase may only be implemented by [com.damdamdeo.pulse.extension.core.usecase.AbstractWriteUseCase, com.damdamdeo.pulse.extension.core.usecase.AbstractCreationalWriteUseCase, com.damdamdeo.pulse.extension.core.connecteduser.registration.AbstractRegistrationWriteUseCase, com.damdamdeo.pulse.extension.core.connecteduser.update.AbstractUpdateUserNameWriteUseCase, com.damdamdeo.pulse.extension.core.usecase.GuardWriteUseCase]")
                    .hasNoSuppressedExceptions());

    @Test
    void test() {
        Assertions.fail("Startup should have failed");
    }

    static class CreateTodoWriteUseCase implements WriteUseCase<TodoId, CreateTodo, TodoAggregateRoot, TodoCheckable, Todo> {

        @Override
        public WriteResult<TodoId, Todo> execute(final CreateTodo command) throws WriteUseCaseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public List<Permission<TodoId, CreateTodo>> permissions() {
            return List.of(new Everyone<>());
        }
    }
}
