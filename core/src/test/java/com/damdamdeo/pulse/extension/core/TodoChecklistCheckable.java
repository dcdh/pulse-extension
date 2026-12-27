package com.damdamdeo.pulse.extension.core;

import java.util.Objects;

public record TodoChecklistCheckable(TodoChecklistId todoChecklistId, Description description) implements Checkable {

    public TodoChecklistCheckable {
        Objects.requireNonNull(todoChecklistId);
        Objects.requireNonNull(description);
    }

    public static TodoChecklistCheckable from(final TodoChecklistAggregateRoot todoChecklist) {
        return new TodoChecklistCheckable(todoChecklist.id(), todoChecklist.description());
    }
}
