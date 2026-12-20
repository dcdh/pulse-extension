package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.TodoCheckable;

import java.util.Objects;

public final class TodoIsImportantSpec implements CompositeSpecification<TodoCheckable> {

    @Override
    public boolean isSatisfiedBy(final TodoCheckable todo, final ExecutionContext executionContext) {
        Objects.requireNonNull(todo);
        Objects.requireNonNull(executionContext);
        return todo.important();
    }
}
