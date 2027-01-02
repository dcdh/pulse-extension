package com.damdamdeo.pulse.extension.writer.deployment.writeusecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.event.ExecutedByEvent;
import com.damdamdeo.pulse.extension.core.event.NewTodoCreated;
import com.damdamdeo.pulse.extension.core.event.VersionizedEvent;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.usecase.*;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;
import com.damdamdeo.pulse.extension.writer.deployment.AbstractWriterTest;
import com.damdamdeo.pulse.extension.writer.deployment.CommandHandlerTest;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class WriteUseCaseTest extends AbstractWriterTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardWriteUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(CommandHandlerTest.DuplicateTodoException.class,
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class))
            .withConfigurationResource("application.properties");

    static class NoAudienceCreateTodoWriteUseCase extends AbstractCreationalWriteUseCase<TodoId, CreateTodo, TodoAggregateRoot, TodoCheckable, TodoView> {

        protected NoAudienceCreateTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                                   final ExecutionContextProvider executionContextProvider) {
            super(commandHandler, executionContextProvider);
        }

        @Override
        public List<Permission<TodoId, CreateTodo>> permissions() {
            return List.of();
        }

        @Override
        protected Function<SequenceNumber, TodoId> creational(final CreateTodo createTodo) {
            Objects.requireNonNull(createTodo);
            return sequenceNumber -> {
                throw new RuntimeException("Should not be called");
            };
        }

        @Override
        protected Function<TodoId, DuplicateAggregateException> duplicateAggregateException() {
            return todoId -> {
                throw new RuntimeException("Should not be called");
            };
        }

        @Override
        protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                              final ExecutionContext executionContext) throws WriteUseCaseException {
            return new WriteResult<>(TodoView.newBuilder().with(handled.aggregateRoot()).build(executionContext), handled.id(), handled.events());
        }
    }

    static abstract class AbstractTodoWriteUseCase<C extends Command<TodoId>> extends AbstractWriteUseCase<TodoId, C, TodoAggregateRoot, TodoCheckable, TodoView> {

        protected AbstractTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                           final ExecutionContextProvider executionContextProvider) {
            super(commandHandler, executionContextProvider);
        }

        @Override
        protected Supplier<MissingAggregateException> missingAggregateException() {
            throw new RuntimeException("Should not be called");
        }

        @Override
        protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                              final ExecutionContext executionContext) throws WriteUseCaseException {
            throw new RuntimeException("Should not be called");
        }

        @Override
        public List<Permission<TodoId, C>> permissions() {
            throw new RuntimeException("Should not be called");
        }
    }

    static class MarkTodoAsDoneTodoWriteUseCase extends AbstractTodoWriteUseCase<MarkTodoAsDone> {

        protected MarkTodoAsDoneTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                                 final ExecutionContextProvider executionContextProvider) {
            super(commandHandler, executionContextProvider);
        }
    }

    @Inject
    DataSource dataSource;

    @Inject
    CreateTodoWriteUseCase createTodoWriteUseCase;

    @Inject
    UseCaseExceptionTodoWriteUseCase useCaseExceptionTodoWriteUseCase;

    @Inject
    NoAudienceCreateTodoWriteUseCase noAudienceCreateTodoWriteUseCase;

    @Inject
    ExecutionContextProvider executionContextProvider;

    @Inject
    Instance<MarkTodoAsDoneTodoWriteUseCase> markTodoAsDoneTodoWriteUseCaseInstance;

    @Test
    void shouldBeOkWhenUsingAbstractWriteUseCase() {
        assertThat(markTodoAsDoneTodoWriteUseCaseInstance.isResolvable()).isTrue();
    }

    @Test
    void shouldFailWhenNoAudienceIsDefined() {
        assertThatThrownBy(() -> noAudienceCreateTodoWriteUseCase.execute(new CreateTodo(new Description("lorem ipsum"), Owner.USER_1)))
                .isExactlyInstanceOf(WriteUseCaseException.class)
                .hasFieldOrPropertyWithValue("writeUseCaseExceptionCode", WriteUseCaseExceptionCode.FORBIDDEN)
                .cause()
                .isExactlyInstanceOf(UnauthorizedException.class);
    }

    @Order(1)
    @Test
    void shouldCreateTodo() throws WriteUseCaseException {
        // Given

        // When
        final WriteResult<TodoId, TodoView> loremIpsum = createTodoWriteUseCase.execute(new CreateTodo(new Description("lorem ipsum"), Owner.USER_1));

        // Then
        assertAll(
                () -> assertThat(loremIpsum).isEqualTo(
                        new WriteResult<>(
                                TodoView.newBuilder().with(new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1))
                                        .build(executionContextProvider.provide()),
                                TodoId.USER_1_TODO_1,
                                List.of(new VersionizedEvent<>(
                                        new AggregateVersion(0), new ExecutedByEvent<>(
                                        new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE))))),
                () -> assertThat(listEventsAggregateRootId(dataSource)).containsExactly("U000001-T000001")
        );
    }

    @Order(2)
    @Test
    void shouldRollbackOnUseCaseException() {
        // Given

        // When
        assertThatThrownBy(() -> useCaseExceptionTodoWriteUseCase.execute(new CreateTodo(new Description("lorem ipsum"), Owner.USER_1)))
                .isInstanceOf(WriteUseCaseException.class)
                .hasRootCauseInstanceOf(RuntimeException.class)
                .hasRootCauseMessage("Something wrong happened");

        // Then
        assertThat(listEventsAggregateRootId(dataSource)).containsExactly("U000001-T000001");
    }

    static class CreateTodoWriteUseCase extends AbstractCreationalWriteUseCase<TodoId, CreateTodo, TodoAggregateRoot, TodoCheckable, TodoView> {

        protected CreateTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                         final ExecutionContextProvider executionContextProvider) {
            super(commandHandler, executionContextProvider);
        }

        @Override
        protected Function<SequenceNumber, TodoId> creational(final CreateTodo createTodo) {
            Objects.requireNonNull(createTodo);
            return sequenceNumber -> new TodoId(UserId.USER_1, sequenceNumber);
        }

        @Override
        protected Function<TodoId, DuplicateAggregateException> duplicateAggregateException() {
            return todoId -> {
                throw new IllegalStateException("Should not be called");
            };
        }

        @Override
        protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                              final ExecutionContext executionContext) throws WriteUseCaseException {
            return new WriteResult<>(TodoView.newBuilder().with(handled.aggregateRoot()).build(executionContext), handled.id(), handled.events());
        }

        @Override
        public List<Permission<TodoId, CreateTodo>> permissions() {
            return List.of(new Everyone<>());
        }
    }

    static class UseCaseExceptionTodoWriteUseCase extends AbstractWriteUseCase<TodoId, CreateTodo, TodoAggregateRoot, TodoCheckable, TodoView> {

        protected UseCaseExceptionTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                                   final ExecutionContextProvider executionContextProvider) {
            super(commandHandler, executionContextProvider);
        }

        @Override
        protected CreateTodo onBefore(final CreateTodo command) throws WriteUseCaseException {
            throw new WriteUseCaseException(new RuntimeException("Something wrong happened"), WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }

        @Override
        protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                              final ExecutionContext executionContext) throws WriteUseCaseException {
            return new WriteResult<>(TodoView.newBuilder().with(handled.aggregateRoot()).build(executionContext), handled.id(), handled.events());
        }

        @Override
        public List<Permission<TodoId, CreateTodo>> permissions() {
            return List.of(new Everyone<>());
        }

        @Override
        protected Supplier<MissingAggregateException> missingAggregateException() {
            throw new IllegalStateException("Should not be called");
        }
    }
}
