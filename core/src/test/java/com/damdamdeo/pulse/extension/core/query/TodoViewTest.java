package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class TodoViewTest {

    @Mock
    ExecutionContext executionContext;

    @Test
    void shouldComputeAvailableActions() {
        // Given
        final Owner owner = new Owner(UserId.USER_2);
        final TodoEntity todoEntity = new TodoEntity(TodoId.USER_1_TODO_1,
                new Description("description"), Status.IN_PROGRESS, true, false, List.of(), owner);

        // When
        final TodoView todoView = TodoView.newBuilder().with(todoEntity).build(executionContext);

        // Then
        assertThat(todoView).isEqualTo(new TodoView(todoEntity, List.of("markTodoAsDone")));
    }
}
