package com.damdamdeo.pulse.extension.core.connecteduser.update;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.connectionidentifier.*;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseExceptionCode;

import java.util.Objects;

public abstract class AbstractUpdateUserNameWriteUseCase<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable>
        implements WriteUseCase<K, C, A, T> {

    private final CommandHandler<A, T, K> commandHandler;
    private final ConnectionIdentifierProvider connectionIdentifierProvider;
    private final ConnectionIdentifierRepository connectionIdentifierRepository;

    protected AbstractUpdateUserNameWriteUseCase(final CommandHandler<A, T, K> commandHandler,
                                                 final ConnectionIdentifierProvider connectionIdentifierProvider,
                                                 final ConnectionIdentifierRepository connectionIdentifierRepository) {
        this.commandHandler = Objects.requireNonNull(commandHandler);
        this.connectionIdentifierProvider = Objects.requireNonNull(connectionIdentifierProvider);
        this.connectionIdentifierRepository = Objects.requireNonNull(connectionIdentifierRepository);
    }

    @Override
    public final Handled<A, T, K> execute(final C updateUserNameCommand) throws WriteUseCaseException {
        Objects.requireNonNull(updateUserNameCommand);
        try {
            final ConnectionIdentifier connectionIdentifier = connectionIdentifierProvider.provide();
            final Handled<A, T, K> handled = commandHandler.handle(updateUserNameCommand, UnknownUserNameException::new);
            try {
                connectionIdentifierRepository.store(connectionIdentifier, handled.id());
            } catch (final DuplicateConnectionIdentifierException e) {
                // do nothing
            }
            onUserNameUpdated(handled, updateUserNameCommand);
            return handled;
        } catch (final ConnectionIdentifierProviderException | ConnectionIdentifierRepositoryException exception) {
            throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        } catch (final CommandException commandException) {
            final WriteUseCaseExceptionCode useCaseExceptionCode = switch (commandException.commandExceptionCode()) {
                case BUSINESS_FAILURE -> WriteUseCaseExceptionCode.BUSINESS_FAILURE;
                case INFRASTRUCTURE_FAILURE -> WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
            };
            throw new WriteUseCaseException(commandException, useCaseExceptionCode);
        }
    }

    protected abstract void onUserNameUpdated(Handled<A, T, K> handled, C updateUserNameCommand) throws WriteUseCaseException;
}
