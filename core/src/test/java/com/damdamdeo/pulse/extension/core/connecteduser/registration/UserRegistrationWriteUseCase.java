package com.damdamdeo.pulse.extension.core.connecteduser.registration;

import com.damdamdeo.pulse.extension.core.SequenceNumber;
import com.damdamdeo.pulse.extension.core.User;
import com.damdamdeo.pulse.extension.core.UserCheckable;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.RegisterUser;
import com.damdamdeo.pulse.extension.core.connectionidentifier.ConnectionIdentifierProvider;
import com.damdamdeo.pulse.extension.core.connectionidentifier.ConnectionIdentifierRepository;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;

import java.util.Objects;

public class UserRegistrationWriteUseCase extends AbstractRegistrationWriteUseCase<UserId, RegisterUser, User, UserCheckable> {

    protected UserRegistrationWriteUseCase(final CommandHandler<User, UserCheckable, UserId> commandHandler,
                                           final ConnectionIdentifierProvider connectionIdentifierProvider,
                                           final ConnectionIdentifierRepository connectionIdentifierRepository) {
        super(commandHandler, connectionIdentifierProvider, connectionIdentifierRepository);
    }

    @Override
    protected UserId from(final SequenceNumber sequenceNumber) {
        return new UserId(sequenceNumber);
    }

    @Override
    protected void onUserNameRegistered(final Handled<User, UserCheckable, UserId> handled, final RegisterUser registrationCommand) throws WriteUseCaseException {
        Objects.requireNonNull(handled);
        Objects.requireNonNull(registrationCommand);
    }
}
