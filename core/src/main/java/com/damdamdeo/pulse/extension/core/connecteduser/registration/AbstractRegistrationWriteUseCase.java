package com.damdamdeo.pulse.extension.core.connecteduser.registration;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.CreationalCommand;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.connectionidentifier.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.usecase.*;
import com.damdamdeo.pulse.extension.core.usecase.permission.AnyEndUser;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.Objects;

public abstract class AbstractRegistrationWriteUseCase<K extends AggregateId, C extends CreationalCommand<K>, A extends AggregateRoot<K, T>, T extends Checkable, V extends View>
        implements WriteUseCase<K, C, A, T, V> {

    private final CommandHandler<A, T, K> commandHandler;
    private final ExecutionContextProvider executionContextProvider;
    private final ConnectionIdentifierProvider connectionIdentifierProvider;
    private final ConnectionIdentifierRepository connectionIdentifierRepository;

    protected AbstractRegistrationWriteUseCase(final CommandHandler<A, T, K> commandHandler,
                                               final ExecutionContextProvider executionContextProvider,
                                               final ConnectionIdentifierProvider connectionIdentifierProvider,
                                               final ConnectionIdentifierRepository connectionIdentifierRepository) {
        this.commandHandler = Objects.requireNonNull(commandHandler);
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
        this.connectionIdentifierProvider = Objects.requireNonNull(connectionIdentifierProvider);
        this.connectionIdentifierRepository = Objects.requireNonNull(connectionIdentifierRepository);
    }

    @Override
    public final WriteResult<K, V> execute(final C registrationCommand) throws WriteUseCaseException {
        Objects.requireNonNull(registrationCommand);
        try {
            final ConnectionIdentifier connectionIdentifier = connectionIdentifierProvider.provide();
            final Handled<A, T, K> handled = commandHandler.handle(this::from, registrationCommand, k -> new ConnectedUserAlreadyRegisteredException());
            connectionIdentifierRepository.store(connectionIdentifier, handled.id());
            onUserNameRegistered(handled, registrationCommand);
            return toWriteResult(handled, executionContextProvider.provide());
        } catch (final UseCaseExecutionException useCaseExecutionException) {
            throw new WriteUseCaseException(useCaseExecutionException, useCaseExecutionException.useCaseExceptionCode());
        } catch (final ConnectionIdentifierProviderException | ConnectionIdentifierRepositoryException exception) {
            throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        } catch (final CommandException commandException) {
            final WriteUseCaseExceptionCode useCaseExceptionCode = switch (commandException.commandExceptionCode()) {
                case BUSINESS_FAILURE -> WriteUseCaseExceptionCode.BUSINESS_FAILURE;
                case INFRASTRUCTURE_FAILURE -> WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
            };
            throw new WriteUseCaseException(commandException, useCaseExceptionCode);
        } catch (final DuplicateConnectionIdentifierException exception) {
            throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.BUSINESS_FAILURE);
        }
    }

    protected abstract K from(SequenceNumber sequenceNumber);

    protected abstract void onUserNameRegistered(Handled<A, T, K> handled, C registrationCommand) throws WriteUseCaseException;

    protected abstract WriteResult<K, V> toWriteResult(Handled<A, T, K> handled, ExecutionContext executionContext)
            throws UseCaseExecutionException;

    @Override
    public final List<Permission<K, C>> permissions() {
        return List.of(new AnyEndUser<>());
    }
}
