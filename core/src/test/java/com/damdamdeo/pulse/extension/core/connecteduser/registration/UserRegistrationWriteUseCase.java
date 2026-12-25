package com.damdamdeo.pulse.extension.core.connecteduser.registration;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.RegisterUser;
import com.damdamdeo.pulse.extension.core.connectionidentifier.ConnectionIdentifierProvider;
import com.damdamdeo.pulse.extension.core.connectionidentifier.ConnectionIdentifierRepository;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.usecase.UseCaseExecutionException;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;

import java.util.Objects;

public class UserRegistrationWriteUseCase extends AbstractRegistrationWriteUseCase<UserId, RegisterUser, UserAggregateRoot, UserCheckable, User> {

    protected UserRegistrationWriteUseCase(final CommandHandler<UserAggregateRoot, UserCheckable, UserId> commandHandler,
                                           final ExecutionContextProvider executionContextProvider,
                                           final ConnectionIdentifierProvider connectionIdentifierProvider,
                                           final ConnectionIdentifierRepository connectionIdentifierRepository) {
        super(commandHandler, executionContextProvider, connectionIdentifierProvider, connectionIdentifierRepository);
    }

    @Override
    protected UserId from(final SequenceNumber sequenceNumber) {
        return new UserId(sequenceNumber);
    }

    @Override
    protected void onUserNameRegistered(final Handled<UserAggregateRoot, UserCheckable, UserId> handled, final RegisterUser registrationCommand) throws WriteUseCaseException {
        Objects.requireNonNull(handled);
        Objects.requireNonNull(registrationCommand);
    }

    @Override
    protected WriteResult<UserId, User> toWriteResult(final Handled<UserAggregateRoot, UserCheckable, UserId> handled,
                                                      final ExecutionContext executionContext) throws UseCaseExecutionException {
        return new WriteResult<>(handled.aggregateRoot(), handled.id(), handled.events());
    }
}
