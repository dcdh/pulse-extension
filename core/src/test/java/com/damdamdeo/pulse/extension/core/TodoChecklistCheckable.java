package com.damdamdeo.pulse.extension.core;

import java.util.Objects;

public record TodoChecklistCheckable(TodoChecklistId todoChecklistId, String description) implements Checkable {

    public TodoChecklistCheckable {
        Objects.requireNonNull(todoChecklistId);
        Objects.requireNonNull(description);
    }

    public static TodoChecklistCheckable from(final TodoChecklist todoChecklist) {
        return new TodoChecklistCheckable(todoChecklist.id(), todoChecklist.description());
    }
}
