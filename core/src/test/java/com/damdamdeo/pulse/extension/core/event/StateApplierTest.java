package com.damdamdeo.pulse.extension.core.event;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.executedby.NotAvailableExecutionContextProvider;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class StateApplierTest {

    ExecutionContextProvider executionContextProvider = new NotAvailableExecutionContextProvider();

    @Test
    void shouldApplyEvents() {
        // Given
        final List<ExecutedByEvent<TodoId>> givenExecutedByEvents = List.of(
                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1),
                        executionContextProvider.provide().executedBy()),
                new ExecutedByEvent<>(new TodoMarkedAsDone(), executionContextProvider.provide().executedBy()));

        // When
        final StateApplier<TodoId, TodoAggregateRoot, TodoCheckable> todoStateApplier = new StateApplier<>(
                new ReflectionAggregateRootInstanceCreator(), executionContextProvider, givenExecutedByEvents, TodoAggregateRoot.class,
                TodoId.class, TodoId.USER_1_TODO_1);

        // Then
        assertAll(
                () -> assertThat(todoStateApplier.aggregate().id()).isEqualTo(TodoId.USER_1_TODO_1),
                () -> assertThat(todoStateApplier.aggregate().description().description()).isEqualTo("lorem ipsum"),
                () -> assertThat(todoStateApplier.aggregate().status()).isEqualTo(Status.DONE));
    }

    @Test
    void shouldNewVersionizedEventsIsEmptyWhenCommandsNotCalled() {
        // Given
        final List<ExecutedByEvent<TodoId>> givenExecutedByEvents = List.of(
                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1),
                        executionContextProvider.provide().executedBy()),
                new ExecutedByEvent<>(new TodoMarkedAsDone(), executionContextProvider.provide().executedBy()));

        // When
        final StateApplier<TodoId, TodoAggregateRoot, TodoCheckable> todoStateApplier = new StateApplier<>(
                new ReflectionAggregateRootInstanceCreator(), executionContextProvider, givenExecutedByEvents, TodoAggregateRoot.class,
                TodoId.class, TodoId.USER_1_TODO_1);

        // Then
        assertThat(todoStateApplier.getNewEvents()).isEmpty();
    }

    @Test
    void shouldIncrementOnAppendANewEvent() {
        // Given
        final List<ExecutedByEvent<TodoId>> givenEvents = List.of(
                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1),
                        executionContextProvider.provide().executedBy())
        );
        final StateApplier<TodoId, TodoAggregateRoot, TodoCheckable> todoStateApplier = new StateApplier<>(
                new ReflectionAggregateRootInstanceCreator(), executionContextProvider, givenEvents, TodoAggregateRoot.class,
                TodoId.class, TodoId.USER_1_TODO_1);

        // When
        todoStateApplier.append(new TodoMarkedAsDone());

        // Then
        assertThat(todoStateApplier.getNewEvents()).containsExactly(
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), executionContextProvider.provide().executedBy()))
        );
    }
}
