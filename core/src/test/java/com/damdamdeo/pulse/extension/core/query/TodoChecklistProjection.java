package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.Description;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;

import java.util.List;
import java.util.Objects;

public record TodoChecklistProjection(TodoChecklistId todoChecklistId, Description description,
                                      List<String> actions) implements Projection<TodoChecklistId> {

    public TodoChecklistProjection {
        Objects.requireNonNull(todoChecklistId);
        Objects.requireNonNull(description);
        Objects.requireNonNull(actions);
    }

    @Override
    public ProjectionId<TodoChecklistId> id() {
        return ProjectionId.from(todoChecklistId);
    }
}
