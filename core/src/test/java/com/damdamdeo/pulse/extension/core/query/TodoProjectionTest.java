package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class TodoProjectionTest {

    @Mock
    ExecutionContext executionContext;

    @Test
    void shouldComputeAvailableActions() {
        // Given
        final Owner owner = new Owner(UserId.USER_2);
        final TodoEntity todoEntity = new TodoEntity(TodoId.USER_1_TODO_1,
                new Description("description"), Status.IN_PROGRESS, true, false, List.of(), owner);

        // When
        final TodoProjection todoProjection = TodoProjection.newBuilder().with(todoEntity).build(executionContext);

        // Then
        assertThat(todoProjection).isEqualTo(new TodoProjection(
                ProjectionId.from(TodoId.USER_1_TODO_1),
                new Description("description"),
                Status.IN_PROGRESS,
                false,
                List.of(), owner, List.of("markTodoAsDone")
        ));
    }
}
