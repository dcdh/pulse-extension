package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TodoEntityTest {

    @Test
    void shouldExposeTodoAndPreserveOwnerWhenStatusChanges() {
        final Owner owner = new Owner(UserId.USER_2);
        final TodoEntity todoEntity = new TodoEntity(TodoId.USER_1_TODO_1,
                new Description("description"), Status.IN_PROGRESS, true, false, List.of(), owner);

        assertThat(todoEntity.todoId()).isEqualTo(TodoId.USER_1_TODO_1);
        assertThat(todoEntity.important()).isFalse();
        assertThat(todoEntity.owner()).isEqualTo(owner);

        final TodoEntity done = todoEntity.withStatus(Status.DONE);
        assertThat(done.owner()).isEqualTo(owner);
        assertThat(done.todoId()).isEqualTo(todoEntity.todoId());
        assertThat(todoEntity.status()).isEqualTo(Status.IN_PROGRESS);
    }
}
