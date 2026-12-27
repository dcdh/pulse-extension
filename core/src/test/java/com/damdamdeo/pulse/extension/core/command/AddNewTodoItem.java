package com.damdamdeo.pulse.extension.core.command;

import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.Description;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;
import com.damdamdeo.pulse.extension.core.TodoId;

import java.util.Objects;
import java.util.Optional;

public record AddNewTodoItem(TodoId todoId, Description description) implements CreationalCommand<TodoChecklistId> {

    public AddNewTodoItem {
        Objects.requireNonNull(todoId);
        Objects.requireNonNull(description);
    }

    @Override
    public Optional<BelongsTo> belongsTo() {
        return Optional.of(BelongsTo.from(todoId));
    }
}
