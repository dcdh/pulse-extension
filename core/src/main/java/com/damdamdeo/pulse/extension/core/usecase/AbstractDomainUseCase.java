package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.MissingAggregateException;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;

import java.util.Objects;
import java.util.function.Supplier;

public abstract class AbstractDomainUseCase<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable>
        implements DomainUseCase<K, C, A, T> {

    private final CommandHandler<A, T, K> commandHandler;

    protected AbstractDomainUseCase(final CommandHandler<A, T, K> commandHandler) {
        this.commandHandler = Objects.requireNonNull(commandHandler);
    }

    @Override
    public final Handled<A, T, K> execute(final C command) throws DomainUseCaseException {
        Objects.requireNonNull(command);
        try {
            final C processedCommand = onBefore(command);
            final Handled<A, T, K> handled = commandHandler.handle(processedCommand, missingAggregateException());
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

    protected abstract Supplier<MissingAggregateException> missingAggregateException();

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
