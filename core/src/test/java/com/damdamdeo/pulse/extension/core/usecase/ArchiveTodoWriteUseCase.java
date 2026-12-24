package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.ArchiveTodo;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.function.Supplier;

public class ArchiveTodoWriteUseCase extends AbstractWriteUseCase<TodoId, ArchiveTodo, TodoAggregateRoot, TodoCheckable, Todo> {

    protected ArchiveTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler) {
        super(commandHandler);
    }

    @Override
    protected Supplier<MissingAggregateException> missingAggregateException() {
        return UnknownTodoException::new;
    }

    @Override
    protected WriteResult<TodoId, Todo> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled) {
        return new WriteResult<>(handled.aggregateRoot(), handled.id(), handled.events());
    }

    @Override
    public List<Permission<TodoId, ArchiveTodo>> permissions() {
        return List.of(new Everyone<>());
    }
}
