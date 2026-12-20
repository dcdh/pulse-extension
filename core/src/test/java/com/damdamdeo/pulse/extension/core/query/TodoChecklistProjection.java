package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.TodoChecklistCheckable;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;
import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.List;
import java.util.Objects;

public record TodoChecklistProjection(ProjectionId<TodoChecklistId> todoChecklistId,
                                      String description) implements Projection<TodoChecklistId, TodoChecklistCheckable> {

    public TodoChecklistProjection {
        Objects.requireNonNull(todoChecklistId);
        Objects.requireNonNull(description);
    }

    @Override
    public ProjectionId<TodoChecklistId> id() {
        return todoChecklistId;
    }

    @Override
    public List<Checker<TodoChecklistCheckable>> checkers() {
        return List.of();
    }

    @Override
    public TodoChecklistCheckable checkable() {
        return null;
    }
}
