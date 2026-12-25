package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.MarkTodoAsDone;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.function.Supplier;

public class MarkTodoAsDoneWriteUseCase extends AbstractWriteUseCase<TodoId, MarkTodoAsDone, TodoAggregateRoot, TodoCheckable, TodoView> {

    protected MarkTodoAsDoneWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                                         final ExecutionContextProvider executionContextProvider) {
        super(commandHandler, executionContextProvider);
    }

    @Override
    protected Supplier<MissingAggregateException> missingAggregateException() {
        return UnknownTodoException::new;
    }

    @Override
    protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                          final ExecutionContext executionContext) throws UseCaseExecutionException {
        return new WriteResult<>(
                TodoView.newBuilder().with(handled.aggregateRoot()).build(executionContext),
                handled.id(), handled.events());
    }

    @Override
    public List<Permission<TodoId, MarkTodoAsDone>> permissions() {
        return List.of(new Everyone<>());
    }
}
