package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.BusinessException;
import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.executedby.NotAvailableExecutionContextProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;

class CheckerTest {

    private static final ExecutionContext EXECUTION_CONTEXT = new NotAvailableExecutionContextProvider().provide();

    private static final Checker<TodoCheckable> IMPORTANT_NEXT_IN_PROGRESS = Checker.<TodoCheckable>builder()
            .name("importantNextInProgress")
            .step(Step.<TodoCheckable>builder()
                    .spec(new TodoIsImportantSpec())
                    .exceptionProvider((todo) -> new IllegalStateException("la todo %s doit être importante".formatted(todo.id().id())))
                    .build())
            .step(Step.<TodoCheckable>builder()
                    .spec(new TodoIsInProgressSpec())
                    .exceptionProvider((todo) -> new IllegalStateException("la todo %s doit être in progress".formatted(todo.id().id())))
                    .build())
            .build();

    @Test
    void shouldNotFailWhenTodoIsImportantAndInProgress() {
        // Given
        final TodoCheckable givenTodo = new TodoCheckable(TodoId.USER_1_TODO_1, true, true);

        // When && Then
        assertAll(
                () -> assertThatCode(() -> IMPORTANT_NEXT_IN_PROGRESS.check(givenTodo, EXECUTION_CONTEXT)).doesNotThrowAnyException(),
                () -> assertThat(IMPORTANT_NEXT_IN_PROGRESS.isSatisfiedBy(givenTodo, EXECUTION_CONTEXT)).isTrue());
    }

    @Test
    void shouldFailWhenTodoIsNotImportant() {
        // Given
        final TodoCheckable givenTodo = new TodoCheckable(TodoId.USER_1_TODO_1, true, false);

        // When && Then
        assertAll(
                () -> assertThatThrownBy(() -> IMPORTANT_NEXT_IN_PROGRESS.check(givenTodo, EXECUTION_CONTEXT))
                        .isInstanceOf(BusinessException.class)
                        .hasRootCauseInstanceOf(IllegalStateException.class)
                        .hasRootCauseMessage("la todo U000001-T000001 doit être importante"),
                () -> assertThat(IMPORTANT_NEXT_IN_PROGRESS.isSatisfiedBy(givenTodo, EXECUTION_CONTEXT)).isFalse());
    }

    @Test
    void shouldFailWhenTodoIsImportantAndNotInProgress() {
        // Given
        final TodoCheckable givenTodo = new TodoCheckable(TodoId.USER_1_TODO_1, false, true);

        // When && Then
        assertAll(
                () -> assertThatThrownBy(() -> IMPORTANT_NEXT_IN_PROGRESS.check(givenTodo, EXECUTION_CONTEXT))
                        .isInstanceOf(BusinessException.class)
                        .hasRootCauseInstanceOf(IllegalStateException.class)
                        .hasRootCauseMessage("la todo U000001-T000001 doit être in progress"),
                () -> assertThat(IMPORTANT_NEXT_IN_PROGRESS.isSatisfiedBy(givenTodo, EXECUTION_CONTEXT)).isFalse());
    }
}
