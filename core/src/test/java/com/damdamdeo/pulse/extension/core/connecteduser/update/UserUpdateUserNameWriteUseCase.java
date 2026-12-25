package com.damdamdeo.pulse.extension.core.connecteduser.update;

import com.damdamdeo.pulse.extension.core.User;
import com.damdamdeo.pulse.extension.core.UserAggregateRoot;
import com.damdamdeo.pulse.extension.core.UserCheckable;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.UserUpdateUsername;
import com.damdamdeo.pulse.extension.core.connectionidentifier.ConnectionIdentifierProvider;
import com.damdamdeo.pulse.extension.core.connectionidentifier.ConnectionIdentifierRepository;
import com.damdamdeo.pulse.extension.core.usecase.UseCaseExecutionException;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.Objects;

public class UserUpdateUserNameWriteUseCase extends AbstractUpdateUserNameWriteUseCase<UserId, UserUpdateUsername, UserAggregateRoot, UserCheckable, User> {

    protected UserUpdateUserNameWriteUseCase(final CommandHandler<UserAggregateRoot, UserCheckable, UserId> commandHandler,
                                             final ConnectionIdentifierProvider connectionIdentifierProvider,
                                             final ConnectionIdentifierRepository connectionIdentifierRepository) {
        super(commandHandler, connectionIdentifierProvider, connectionIdentifierRepository);
    }

    @Override
    protected void onUserNameUpdated(final Handled<UserAggregateRoot, UserCheckable, UserId> handled, final UserUpdateUsername updateUserNameCommand) throws WriteUseCaseException {
        Objects.requireNonNull(handled);
        Objects.requireNonNull(updateUserNameCommand);
    }

    @Override
    protected WriteResult<UserId, User> toWriteResult(final Handled<UserAggregateRoot, UserCheckable, UserId> handled)
            throws UseCaseExecutionException {
        return new WriteResult<>(handled.aggregateRoot(), handled.id(), handled.events());
    }

    @Override
    public List<Permission<UserId, UserUpdateUsername>> permissions() {
        return List.of(new Everyone<>());
    }
}
