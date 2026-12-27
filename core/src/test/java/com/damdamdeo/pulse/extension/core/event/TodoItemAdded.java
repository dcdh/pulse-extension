package com.damdamdeo.pulse.extension.core.event;

import com.damdamdeo.pulse.extension.core.Description;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;

import java.util.Objects;

public record TodoItemAdded(Description description) implements Event<TodoChecklistId> {

    public TodoItemAdded {
        Objects.requireNonNull(description);
    }
}
