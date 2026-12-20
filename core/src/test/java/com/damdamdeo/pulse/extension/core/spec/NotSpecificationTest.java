package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.executedby.NotAvailableExecutionContextProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotSpecificationTest {

    private static ExecutionContext EXECUTION_CONTEXT = new NotAvailableExecutionContextProvider().provide();

    private static final Specification<TodoCheckable> NOT_IMPORTANT = new TodoIsImportantSpec().not();

    @Test
    void shouldBeTrueWhenTodoIsNotImportant() {
        // Given
        final TodoCheckable givenTodo = new TodoCheckable(TodoId.USER_1_TODO_1, true, false);

        // When
        final boolean isSatisfiedBy = NOT_IMPORTANT.isSatisfiedBy(givenTodo, EXECUTION_CONTEXT);

        // Then
        assertThat(isSatisfiedBy).isTrue();
    }

    @Test
    void shouldBeFalseWhenTodoIsImportant() {
        // Given
        final TodoCheckable givenTodo = new TodoCheckable(TodoId.USER_1_TODO_1, true, true);

        // When
        final boolean isSatisfiedBy = NOT_IMPORTANT.isSatisfiedBy(givenTodo, EXECUTION_CONTEXT);

        // Then
        assertThat(isSatisfiedBy).isFalse();
    }
}
