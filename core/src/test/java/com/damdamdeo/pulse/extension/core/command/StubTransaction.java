package com.damdamdeo.pulse.extension.core.command;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;

public final class StubTransaction implements Transaction {

    @Override
    public <A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> Handled<A, T, K> requiringNew(
            final CommandCallable<Handled<A, T, K>> callable) throws CommandException {
        return callable.call();
    }

    @Override
    public <A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> Handled<A, T, K> joiningExisting(
            final CommandCallable<Handled<A, T, K>> callable) throws CommandException {
        return callable.call();
    }
}
