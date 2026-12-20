package com.damdamdeo.pulse.extension.core.connecteduser.registration;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.SequenceNumber;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.CreationalCommand;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.connectionidentifier.*;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCase;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseExceptionCode;
import com.damdamdeo.pulse.extension.core.usecase.permission.AnyEndUser;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.Objects;

public abstract class AbstractRegistrationDomainUseCase<K extends AggregateId, C extends CreationalCommand<K>, A extends AggregateRoot<K, T>, T extends Checkable>
        implements DomainUseCase<K, C, A, T> {

    private final CommandHandler<A, T, K> commandHandler;
    private final ConnectionIdentifierProvider connectionIdentifierProvider;
    private final ConnectionIdentifierRepository connectionIdentifierRepository;

    protected AbstractRegistrationDomainUseCase(final CommandHandler<A, T, K> commandHandler,
                                                final ConnectionIdentifierProvider connectionIdentifierProvider,
                                                final ConnectionIdentifierRepository connectionIdentifierRepository) {
        this.commandHandler = Objects.requireNonNull(commandHandler);
        this.connectionIdentifierProvider = Objects.requireNonNull(connectionIdentifierProvider);
        this.connectionIdentifierRepository = Objects.requireNonNull(connectionIdentifierRepository);
    }

    @Override
    public final Handled<A, T, K> execute(final C registrationCommand) throws DomainUseCaseException {
        Objects.requireNonNull(registrationCommand);
        try {
            final ConnectionIdentifier connectionIdentifier = connectionIdentifierProvider.provide();
            final Handled<A, T, K> handled = commandHandler.handle(this::from, registrationCommand, k -> new ConnectedUserAlreadyRegisteredException());
            connectionIdentifierRepository.store(connectionIdentifier, handled.id());
            onUserNameRegistered(handled, registrationCommand);
            return handled;
        } catch (final ConnectionIdentifierProviderException | ConnectionIdentifierRepositoryException exception) {
            throw new DomainUseCaseException(exception, DomainUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        } catch (final CommandException commandException) {
            final DomainUseCaseExceptionCode useCaseExceptionCode = switch (commandException.commandExceptionCode()) {
                case BUSINESS_FAILURE -> DomainUseCaseExceptionCode.BUSINESS_FAILURE;
                case INFRASTRUCTURE_FAILURE -> DomainUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
            };
            throw new DomainUseCaseException(commandException, useCaseExceptionCode);
        } catch (final DuplicateConnectionIdentifierException exception) {
            throw new DomainUseCaseException(exception, DomainUseCaseExceptionCode.BUSINESS_FAILURE);
        }
    }

    protected abstract K from(SequenceNumber sequenceNumber);

    protected abstract void onUserNameRegistered(Handled<A, T, K> handled, C registrationCommand) throws DomainUseCaseException;

    @Override
    public final List<Permission<K, C>> permissions() {
        return List.of(new AnyEndUser<>());
    }
}
