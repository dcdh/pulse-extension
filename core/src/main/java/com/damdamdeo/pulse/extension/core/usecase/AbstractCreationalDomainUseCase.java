package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.CreationalCommand;
import com.damdamdeo.pulse.extension.core.command.Handled;

import java.util.Objects;
import java.util.function.Function;

public abstract class AbstractCreationalDomainUseCase<K extends AggregateId, C extends CreationalCommand<K>, A extends AggregateRoot<K, T>, T extends Checkable>
        implements DomainUseCase<K, C, A, T> {

    private final CommandHandler<A, T, K> commandHandler;

    protected AbstractCreationalDomainUseCase(final CommandHandler<A, T, K> commandHandler) {
        this.commandHandler = Objects.requireNonNull(commandHandler);
    }

    @Override
    public final Handled<A, T, K> execute(final C command) throws DomainUseCaseException {
        Objects.requireNonNull(command);
        try {
            final C processedCommand = onBefore(command);
            final Handled<A, T, K> handled = commandHandler.handle(creational(processedCommand), processedCommand, duplicateAggregateException());
            return onAfter(command, handled);
        } catch (final UseCaseExecutionException useCaseExecutionException) {
            throw new DomainUseCaseException(useCaseExecutionException, useCaseExecutionException.useCaseExceptionCode());
        } catch (final CommandException commandException) {
            final DomainUseCaseExceptionCode useCaseExceptionCode = switch (commandException.commandExceptionCode()) {
                case BUSINESS_FAILURE -> DomainUseCaseExceptionCode.BUSINESS_FAILURE;
                case INFRASTRUCTURE_FAILURE -> DomainUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
            };
            throw new DomainUseCaseException(commandException, useCaseExceptionCode);
        }
    }

    /**
     * Implements this method to provide the creational function.
     *
     * @param command to add context to aggregate id
     * @return
     */
    protected abstract Function<SequenceNumber, K> creational(C command);

    /**
     * Implements this method to provide the duplicate aggregate exception function.
     *
     * @return
     */
    protected abstract Function<K, DuplicateAggregateException> duplicateAggregateException();

    /**
     * Override this method to perform any pre-processing before the command is handled.
     *
     * @param command
     * @return
     * @throws UseCaseExecutionException
     */
    protected C onBefore(final C command) throws UseCaseExecutionException {
        Objects.requireNonNull(command);
        return command;
    }

    /**
     * Override this method to perform any post-processing after the command is handled.
     *
     * @param command
     * @param handled
     * @return
     * @throws UseCaseExecutionException
     */
    protected Handled<A, T, K> onAfter(final C command, final Handled<A, T, K> handled) throws UseCaseExecutionException {
        Objects.requireNonNull(command);
        Objects.requireNonNull(handled);
        return handled;
    }
}
