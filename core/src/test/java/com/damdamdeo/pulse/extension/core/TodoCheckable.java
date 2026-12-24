package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.query.TodoProjection;

import java.util.Objects;

public record TodoCheckable(TodoId id, boolean isInProgress, boolean important) implements Checkable {

    public TodoCheckable {
        Objects.requireNonNull(id);
    }

    public static TodoCheckable from(final Todo todo) {
        return new TodoCheckable(todo.todoId(), todo.isInProgress(), todo.important());
    }

    public static TodoCheckable from(final TodoAggregateRoot todoAggregateRoot) {
        Objects.requireNonNull(todoAggregateRoot);
        return new TodoCheckable(todoAggregateRoot.id(), todoAggregateRoot.isInProgress(), todoAggregateRoot.important());
    }

    public static TodoCheckable from(final TodoProjection todoProjection) {
        Objects.requireNonNull(todoProjection);
        return new TodoCheckable(todoProjection.id().linkTo(), Status.IN_PROGRESS.equals(todoProjection.status()),
                todoProjection.important());
    }
}
