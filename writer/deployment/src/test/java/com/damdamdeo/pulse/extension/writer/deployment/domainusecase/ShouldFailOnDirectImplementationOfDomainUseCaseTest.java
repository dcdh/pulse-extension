package com.damdamdeo.pulse.extension.writer.deployment.domainusecase;

import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.command.CreateTodo;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCase;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseException;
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

class ShouldFailOnDirectImplementationOfDomainUseCaseTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class,
                    AbstractWriterTest.InMemoryTodoRepository.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties")
            .assertException(throwable -> assertThat(throwable)
                    .isExactlyInstanceOf(DeploymentException.class)
                    .rootCause()
                    .isExactlyInstanceOf(IllegalStateException.class)
                    .hasMessage("Illegal DomainUseCase implementation: com.damdamdeo.pulse.extension.writer.deployment.domainusecase.ShouldFailOnDirectImplementationOfDomainUseCaseTest$CreateTodoDomainUseCase. DomainUseCase may only be implemented by [com.damdamdeo.pulse.extension.core.usecase.AbstractDomainUseCase, com.damdamdeo.pulse.extension.core.usecase.AbstractCreationalDomainUseCase, com.damdamdeo.pulse.extension.core.connecteduser.registration.AbstractRegistrationDomainUseCase, com.damdamdeo.pulse.extension.core.connecteduser.update.AbstractUpdateUserNameUseCase, com.damdamdeo.pulse.extension.core.usecase.GuardDomainUseCase]")
                    .hasNoSuppressedExceptions());

    @Test
    void test() {
        Assertions.fail("Startup should have failed");
    }

    static class CreateTodoDomainUseCase implements DomainUseCase<TodoId, CreateTodo, TodoAggregateRoot, TodoCheckable> {

        @Override
        public Handled<TodoAggregateRoot, TodoCheckable, TodoId> execute(final CreateTodo command) throws DomainUseCaseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public List<Permission<TodoId, CreateTodo>> permissions() {
            return List.of(new Everyone<>());
        }
    }
}
