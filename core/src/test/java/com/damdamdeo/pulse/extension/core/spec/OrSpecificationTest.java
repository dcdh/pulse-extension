package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.executedby.NotAvailableExecutionContextProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrSpecificationTest {

    private static final Specification<TodoCheckable> IMPORTANT_OR_IN_PROGRESS = new TodoIsImportantSpec()
            .or(new TodoIsInProgressSpec());

    @ParameterizedTest
    @CsvSource(textBlock = """
            # givenStatus, givenImportant, expected
            IN_PROGRESS, true, true
            IN_PROGRESS, false, true
            DONE, true, true
            DONE, false, false
            """
    )
    void shouldValidateSpecification(final Status givenStatus, final boolean givenImportant, final boolean expected) {
        // Given
        final boolean status = switch (givenStatus) {
            case IN_PROGRESS -> true;
            case DONE -> false;
            case ARCHIVED -> false;
        };
        final TodoCheckable givenTodo = new TodoCheckable(TodoId.USER_1_TODO_1, status, givenImportant);

        // When
        final boolean isSatisfiedBy = IMPORTANT_OR_IN_PROGRESS.isSatisfiedBy(givenTodo, new NotAvailableExecutionContextProvider().provide());

        // Then
        assertThat(isSatisfiedBy).isEqualTo(expected);
    }
}
