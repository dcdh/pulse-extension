package com.damdamdeo.pulse.extension.core.command;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;

@FunctionalInterface
public interface CommandHandlerRegistry {

    <A extends AggregateRoot<?, ?>> A execute(final AggregateId id, final CommandCallable<A> commandLogic)
            throws CommandException;
}
