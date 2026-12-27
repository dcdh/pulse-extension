package com.damdamdeo.pulse.extension.it.infra;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.connecteduser.registration.UserRegistrationWriteUseCase;
import com.damdamdeo.pulse.extension.it.domain.CreationalWorkflow;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

@ApplicationScoped
public class ApplicationProducers {

    @Produces
    @ApplicationScoped
    CreationalWorkflow creationalWorkflow(final UserRegistrationWriteUseCase userRegistrationWriteUseCase,
                                          final CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> todoCommandHandler,
                                          final CommandHandler<TodoChecklistAggregateRoot, TodoChecklistCheckable, TodoChecklistId> todoChecklistCommandHandler) {
        return new CreationalWorkflow(userRegistrationWriteUseCase, todoCommandHandler, todoChecklistCommandHandler);
    }
}
