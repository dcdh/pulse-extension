package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.CreateTodo;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.function.Function;

public final class CreateTodoWriteUseCase extends AbstractCreationalWriteUseCase<TodoId, CreateTodo, TodoAggregateRoot, TodoCheckable, TodoView> {

    CreateTodoWriteUseCase(final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler,
                           final ExecutionContextProvider executionContextProvider) {
        super(commandHandler, executionContextProvider);
    }

    @Override
    protected Function<SequenceNumber, TodoId> creational(final CreateTodo command) {
        return sequenceNumber -> new TodoId(UserId.USER_1, sequenceNumber);
    }

    @Override
    protected Function<TodoId, DuplicateAggregateException> duplicateAggregateException() {
        return todoId -> new DuplicateTodoException();
    }

    @Override
    protected WriteResult<TodoId, TodoView> toWriteResult(final Handled<TodoAggregateRoot, TodoCheckable, TodoId> handled,
                                                          final ExecutionContext executionContext) throws UseCaseExecutionException {
        return new WriteResult<>(
                TodoView.newBuilder().with(handled.aggregateRoot()).build(executionContext),
                handled.id(), handled.events());
    }

    @Override
    public List<Permission<TodoId, CreateTodo>> permissions() {
        return List.of(new Everyone<>());
    }
}
