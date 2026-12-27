package com.damdamdeo.pulse.extension.it.domain;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.connecteduser.registration.UserRegistrationWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseExceptionCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class CreationalWorkflow {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreationalWorkflow.class);

    private final UserRegistrationWriteUseCase userRegistrationWriteUseCase;
    private final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> todoCommandHandler;
    private final CommandHandler<TodoChecklistAggregateRoot, TodoChecklistCheckable, TodoChecklistId> todoChecklistCommandHandler;

    public CreationalWorkflow(final UserRegistrationWriteUseCase userRegistrationWriteUseCase,
                              final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> todoCommandHandler,
                              final CommandHandler<TodoChecklistAggregateRoot, TodoChecklistCheckable, TodoChecklistId> todoChecklistCommandHandler) {
        this.userRegistrationWriteUseCase = Objects.requireNonNull(userRegistrationWriteUseCase);
        this.todoCommandHandler = Objects.requireNonNull(todoCommandHandler);
        this.todoChecklistCommandHandler = Objects.requireNonNull(todoChecklistCommandHandler);
    }

    public TodoAggregateRoot execute(final InitialiserCommand initialiserCommand) throws WriteUseCaseException {
        Objects.requireNonNull(initialiserCommand);
        final WriteResult<UserId, UserView> user = userRegistrationWriteUseCase.execute(new RegisterUser());
        LOGGER.info("User registered : {}", user);

        try {
            final Handled<TodoAggregateRoot, TodoCheckable, TodoId> todoCreated = todoCommandHandler.handle(sequenceNumber -> new TodoId(user.id(), sequenceNumber),
                    new CreateTodo(new Description("lorem ipsum"), Owner.USER_1), DuplicateTodoException::new);
            LOGGER.info("Todo created : {}", todoCreated);

            final Handled<TodoChecklistAggregateRoot, TodoChecklistCheckable, TodoChecklistId> todoChecklistAdded = todoChecklistCommandHandler.handle(sequenceNumber -> new TodoChecklistId(todoCreated.id(), sequenceNumber),
                    new AddNewTodoItem(todoCreated.id(), new Description("Make it works !")), DuplicateTodoChecklistException::new);
            LOGGER.info("TodoChecklist added : {}", todoChecklistAdded);
            return todoCreated.aggregateRoot();
        } catch (final CommandException exception) {
            throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }
}
