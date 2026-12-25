package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.CreationalCommand;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;

import java.util.Objects;
import java.util.function.Function;

public abstract class AbstractCreationalWriteUseCase<K extends AggregateId, C extends CreationalCommand<K>, A extends AggregateRoot<K, T>, T extends Checkable, V extends View>
        implements WriteUseCase<K, C, A, T, V> {

    private final CommandHandler<A, T, K> commandHandler;
    private final ExecutionContextProvider executionContextProvider;

    protected AbstractCreationalWriteUseCase(final CommandHandler<A, T, K> commandHandler,
                                             final ExecutionContextProvider executionContextProvider) {
        this.commandHandler = Objects.requireNonNull(commandHandler);
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
    }

    @Override
    public final WriteResult<K, V> execute(final C command) throws WriteUseCaseException {
        Objects.requireNonNull(command);
        try {
            final C processedCommand = onBefore(command);
            final Handled<A, T, K> handled = commandHandler.handle(creational(processedCommand), processedCommand, duplicateAggregateException());
            final Handled<A, T, K> onAfterProcessed = onAfter(command, handled);
            return toWriteResult(onAfterProcessed, executionContextProvider.provide());
        } catch (final UseCaseExecutionException useCaseExecutionException) {
            throw new WriteUseCaseException(useCaseExecutionException, useCaseExecutionException.useCaseExceptionCode());
        } catch (final CommandException commandException) {
            final WriteUseCaseExceptionCode useCaseExceptionCode = switch (commandException.commandExceptionCode()) {
                case BUSINESS_FAILURE -> WriteUseCaseExceptionCode.BUSINESS_FAILURE;
                case INFRASTRUCTURE_FAILURE -> WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
            };
            throw new WriteUseCaseException(commandException, useCaseExceptionCode);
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

    protected abstract WriteResult<K, V> toWriteResult(Handled<A, T, K> handled, ExecutionContext executionContext)
            throws UseCaseExecutionException;
}
