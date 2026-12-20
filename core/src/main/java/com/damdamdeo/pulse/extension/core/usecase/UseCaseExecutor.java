package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.Handled;

@FunctionalInterface
public interface UseCaseExecutor<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable> {

    Handled<A, T, K> execute(C command) throws DomainUseCaseException;
}
