package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.Description;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;

import java.util.Objects;

public record TodoChecklistEntity(TodoChecklistId todoChecklistId, Description description) {

    public TodoChecklistEntity {
        Objects.requireNonNull(todoChecklistId);
        Objects.requireNonNull(description);
    }
}
