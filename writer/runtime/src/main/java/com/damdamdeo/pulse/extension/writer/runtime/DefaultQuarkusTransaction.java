package com.damdamdeo.pulse.extension.writer.runtime;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.command.CommandCallable;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.Transaction;
import io.quarkus.arc.Unremovable;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.narayana.jta.QuarkusTransactionException;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;

import java.util.Objects;

@ApplicationScoped
@Unremovable
@Reserve
@Priority(0)
public final class DefaultQuarkusTransaction implements Transaction {

    @Override
    public <A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> Handled<A, T, K> requiringNew(
            final CommandCallable<Handled<A, T, K>> callable) throws CommandException {
        Objects.requireNonNull(callable);
        try {
            return QuarkusTransaction.requiringNew().call(callable::call);
        } catch (final QuarkusTransactionException quarkusTransactionException) {
            if (quarkusTransactionException.getCause() instanceof CommandException) {
                throw (CommandException) quarkusTransactionException.getCause();
            } else {
                throw new RuntimeException(quarkusTransactionException.getCause());
            }
        }
    }

    @Override
    public <A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> Handled<A, T, K> joiningExisting(
            final CommandCallable<Handled<A, T, K>> callable) throws CommandException {
        Objects.requireNonNull(callable);
        try {
            return QuarkusTransaction.joiningExisting().call(callable::call);
        } catch (final QuarkusTransactionException quarkusTransactionException) {
            if (quarkusTransactionException.getCause() instanceof CommandException) {
                throw (CommandException) quarkusTransactionException.getCause();
            } else {
                throw new RuntimeException(quarkusTransactionException.getCause());
            }
        }
    }
}
