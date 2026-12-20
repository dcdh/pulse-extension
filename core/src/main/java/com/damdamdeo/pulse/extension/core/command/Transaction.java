package com.damdamdeo.pulse.extension.core.command;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;

public interface Transaction {

    <A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> Handled<A, T, K> requiringNew(
            CommandCallable<Handled<A, T, K>> callable) throws CommandException;

    <A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> Handled<A, T, K> joiningExisting(
            CommandCallable<Handled<A, T, K>> callable) throws CommandException;
}
