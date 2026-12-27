package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.AggregateIdDecomposer;
import com.damdamdeo.pulse.extension.core.traceability.ExecutionStatus;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;
import com.damdamdeo.pulse.extension.core.usecase.permission.VisibilityRoleRestricted;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuardWriteUseCaseTest {

    private static final MarkTodoAsDone INPUT = new MarkTodoAsDone(TodoId.USER_1_TODO_1);

    private static final MarkTodoAsDone INPUT_LOCKING_EXCEPTION = new MarkTodoAsDone(TodoId.USER_1_TODO_2);

    @Mock
    ExecutionContextProvider executionContextProvider;

    @Mock
    BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider;

    @Mock
    ExecutedByResolver executedByResolver;

    @Mock
    AggregateIdDecomposer aggregateIdDecomposer;

    @Mock
    CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler;

    @Spy
    DistributedLockManager distributedLockManager = new DistributedLockManager() {
        @Override
        public <K extends AggregateId, C extends Command<K>, V extends View<K>> WriteResult<K, V> executeWithLock(
                final C command, UseCaseExecutor<K, C, V> useCaseExecutor) throws LockingException, WriteUseCaseException {
            if (INPUT_LOCKING_EXCEPTION.equals(command)) {
                throw new LockingException(new RuntimeException("BOOM"));
            }
            return useCaseExecutor.execute(command);
        }
    };

    @Mock
    TraceAppender traceAppender;

    final Supplier<MissingAggregateException> missingAggregateException = () -> {
        throw new RuntimeException("Should not be called");
    };

    StubWriteUseCase decorated;

    private GuardWriteUseCase<TodoId, MarkTodoAsDone, TodoAggregateRoot, TodoCheckable, TodoView> guardWriteUseCase;

    public static class StubWriteUseCase extends AbstractWriteUseCase<TodoId, MarkTodoAsDone, TodoAggregateRoot, TodoCheckable, TodoView> {

        final List<String> called = new ArrayList<>();
        private final List<Permission<TodoId, MarkTodoAsDone>> permissions;
        private final Supplier<MissingAggregateException> missingAggregateException;

        protected StubWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                   final ExecutionContextProvider executionContextProvider,
                                   final List<Permission<TodoId, MarkTodoAsDone>> permissions,
                                   final Supplier<MissingAggregateException> missingAggregateException) {
            super(commandHandler, executionContextProvider);
            this.permissions = permissions;
            this.missingAggregateException = missingAggregateException;
        }

        @Override
        protected MarkTodoAsDone onBefore(final MarkTodoAsDone command) throws WriteUseCaseException {
            called.add("onBefore");
            return command;
        }

        @Override
        protected Handled<TodoAggregateRoot, TodoCheckable, TodoId> onAfter(final MarkTodoAsDone command, final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled) throws WriteUseCaseException {
            called.add("onAfter");
            return super.onAfter(command, handled);
        }

        @Override
        protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                              final ExecutionContext executionContext) throws WriteUseCaseException {
            return new WriteResult<>(
                    TodoView.newBuilder().with(handled.aggregateRoot()).build(executionContext),
                    handled.id(), handled.events());
        }

        @Override
        protected Supplier<MissingAggregateException> missingAggregateException() {
            return missingAggregateException;
        }

        @Override
        public List<Permission<TodoId, MarkTodoAsDone>> permissions() {
            called.add("permissions");
            return permissions;
        }

        public List<String> called() {
            return called;
        }
    }

    @Mock
    ExecutionContext executionContext;

    @Test
    void shouldReturnResultWhenEveryoneAllowsAccess() throws WriteUseCaseException, CommandException {
        // Given
        doReturn(executionContext).when(executionContextProvider).provide();
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new Everyone<>()), missingAggregateException);
        when(commandHandler.handle(INPUT, missingAggregateException)).thenReturn(new Handled<>(
                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1),
                List.of()));
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When
        final WriteResult<TodoId, TodoView> executed = guardWriteUseCase.execute(INPUT);

        // Then
        assertAll(
                () -> assertEquals(new WriteResult<>(TodoView.newBuilder().with(
                                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1))
                        .build(executionContext), TodoId.USER_1_TODO_1, List.of()), executed),
                () -> assertThat(decorated.called()).containsExactly("permissions", "onBefore", "onAfter"),
                () -> verify(commandHandler).handle(any(), any()),
                () -> verify(traceAppender).append(INPUT, List.of(), ExecutionStatus.SUCCESS),
                () -> verify(distributedLockManager).executeWithLock(eq(INPUT), any(UseCaseExecutor.class))
        );
    }

    @Test
    void shouldReturnResultFromFirstAudienceThatAllowsAccess() throws WriteUseCaseException, CommandException {
        // Given
        doReturn(executionContext).when(executionContextProvider).provide();
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new Everyone<>(), new VisibilityRoleRestricted<>()), missingAggregateException);
        when(commandHandler.handle(INPUT, missingAggregateException)).thenReturn(new Handled<>(
                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1), List.of()));
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When
        final WriteResult<TodoId, TodoView> executed = guardWriteUseCase.execute(INPUT);

        // Then
        assertAll(
                () -> assertEquals(new WriteResult<>(TodoView.newBuilder().with(
                                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1))
                        .build(executionContext), TodoId.USER_1_TODO_1, List.of()), executed),
                () -> assertThat(decorated.called()).containsExactly("permissions", "onBefore", "onAfter"),
                () -> verify(commandHandler).handle(any(), any()),
                () -> verify(traceAppender).append(INPUT, List.of(), ExecutionStatus.SUCCESS),
                () -> verify(distributedLockManager).executeWithLock(eq(INPUT), any(UseCaseExecutor.class))
        );
    }

    @Test
    void shouldExecutePermissionsInPriorityOrder() throws WriteUseCaseException, CommandException {
        // Given
        doReturn(executionContext).when(executionContextProvider).provide();
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new Everyone<>(), new VisibilityRoleRestricted<>()), missingAggregateException);
        when(commandHandler.handle(INPUT, missingAggregateException)).thenReturn(new Handled<>(
                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1),
                List.of()));
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When
        final WriteResult<TodoId, TodoView> executed = guardWriteUseCase.execute(INPUT);

        // Then
        assertAll(
                () -> assertEquals(new WriteResult<>(TodoView.newBuilder().with(
                                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1))
                        .build(executionContext), TodoId.USER_1_TODO_1, List.of()), executed),
                () -> assertThat(decorated.called()).containsExactly("permissions", "onBefore", "onAfter"),
                () -> verify(commandHandler).handle(any(), any()),
                () -> verify(traceAppender).append(INPUT, List.of(), ExecutionStatus.SUCCESS)
        );
    }

    @Test
    void shouldNotExecuteFollowingPermissionsWhenEveryoneAllowsAccess() throws WriteUseCaseException, CommandException {
        // Given
        doReturn(executionContext).when(executionContextProvider).provide();
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new Everyone<>(), new VisibilityRoleRestricted<>()), missingAggregateException);
        when(commandHandler.handle(INPUT, missingAggregateException)).thenReturn(new Handled<>(
                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1),
                List.of()));
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When
        final WriteResult<TodoId, TodoView> executed = guardWriteUseCase.execute(INPUT);

        // Then
        assertAll(
                () -> assertEquals(new WriteResult<>(TodoView.newBuilder().with(
                                new TodoAggregateRoot(TodoId.USER_1_TODO_1, new Description("lorem ipsum"), Status.IN_PROGRESS, false, Owner.USER_1))
                        .build(executionContext), TodoId.USER_1_TODO_1, List.of()), executed),
                () -> assertThat(decorated.called()).containsExactly("permissions", "onBefore", "onAfter"),
                () -> verify(traceAppender).append(INPUT, List.of(), ExecutionStatus.SUCCESS),
                () -> verifyNoInteractions(backendUserVisibilityRolesProvider, executedByResolver),
                () -> verify(executionContextProvider).provide(),
                () -> verify(distributedLockManager).executeWithLock(eq(INPUT), any(UseCaseExecutor.class))
        );
    }

    @Test
    void shouldThrowUseCaseExceptionWhenNoAudienceAllowsAccess() {
        // Given
        final ExecutionContext executionContext = new ExecutionContext(
                new ExecutedBy.ServiceAccount("backend"), Set.of("reader"));
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new VisibilityRoleRestricted<>()), missingAggregateException);
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(backendUserVisibilityRolesProvider.provide()).thenReturn(List.of("admin"));

        // When / Then
        assertAll(
                () -> assertThatThrownBy(() -> guardWriteUseCase.execute(INPUT))
                        .isExactlyInstanceOf(WriteUseCaseException.class)
                        .cause()
                        .isExactlyInstanceOf(UnauthorizedException.class),
                () -> assertThat(decorated.called()).containsExactly("permissions"),
                () -> verify(traceAppender).append(INPUT, List.of(), ExecutionStatus.FAILED_UNAUTHORIZED),
                () -> verifyNoInteractions(distributedLockManager)
        );
    }

    @Test
    void shouldThrowUseCaseExceptionWhenUseCaseExceptionFromBusinessException() throws CommandException {
        // Given
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new Everyone<>(), new VisibilityRoleRestricted<>()), missingAggregateException);
        doThrow(new CommandException(new BusinessException(new RuntimeException("BOOM"))))
                .when(commandHandler).handle(INPUT, missingAggregateException);
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When / Then
        assertAll(
                () -> assertThatThrownBy(() -> guardWriteUseCase.execute(INPUT))
                        .isExactlyInstanceOf(WriteUseCaseException.class)
                        .cause()
                        .isExactlyInstanceOf(CommandException.class)
                        .cause()
                        .isExactlyInstanceOf(BusinessException.class),
                () -> assertThat(decorated.called()).containsExactly("permissions", "onBefore"),
                () -> verify(traceAppender).append(INPUT, List.of(), ExecutionStatus.FAILED_BUSINESS),
                () -> verify(distributedLockManager).executeWithLock(eq(INPUT), any(UseCaseExecutor.class))
        );
    }

    @Test
    void shouldThrowUseCaseExceptionFromLockingExceptionOnExecute() throws CommandException {
        // Given
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, List.of(new Everyone<>(), new VisibilityRoleRestricted<>()), missingAggregateException);
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When / Then
        assertAll(
                () -> assertThatThrownBy(() -> guardWriteUseCase.execute(INPUT_LOCKING_EXCEPTION))
                        .isExactlyInstanceOf(WriteUseCaseException.class)
                        .cause()
                        .isExactlyInstanceOf(LockingException.class)
                        .cause()
                        .isExactlyInstanceOf(RuntimeException.class)
                        .hasMessage("BOOM"),
                () -> assertThat(decorated.called()).containsExactly("permissions"),
                () -> verifyNoInteractions(traceAppender),
                () -> verify(distributedLockManager).executeWithLock(eq(INPUT_LOCKING_EXCEPTION), any(UseCaseExecutor.class))
        );
    }

    @Test
    void shouldDelegatePermissions() {
        // Given
        final List<Permission<TodoId, MarkTodoAsDone>> permissions = List.of(new Everyone<>(), new VisibilityRoleRestricted<>());
        decorated = new StubWriteUseCase(commandHandler, executionContextProvider, permissions, missingAggregateException);
        guardWriteUseCase = new GuardWriteUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, aggregateIdDecomposer, decorated, distributedLockManager, traceAppender) {
        };

        // When
        final List<Permission<TodoId, MarkTodoAsDone>> result = guardWriteUseCase.permissions();

        // Then
        assertSame(permissions, result);
    }
}
