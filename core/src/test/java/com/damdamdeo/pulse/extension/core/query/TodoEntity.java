package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.*;

import java.util.List;
import java.util.Objects;

public record TodoEntity(TodoId todoId,
                         Description description,
                         Status status,
                         boolean isInProgress,
                         boolean important,
                         List<TodoChecklistEntity> checklist,
                         Owner owner) implements Todo {

    public TodoEntity {
        Objects.requireNonNull(todoId);
        Objects.requireNonNull(description);
        Objects.requireNonNull(status);
        Objects.requireNonNull(checklist);
        Objects.requireNonNull(owner);
    }

    public TodoEntity withStatus(final Status status) {
        return new TodoEntity(todoId, description, status, isInProgress, important, checklist, owner);
    }
}
