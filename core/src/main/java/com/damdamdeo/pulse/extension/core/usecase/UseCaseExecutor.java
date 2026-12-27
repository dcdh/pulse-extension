package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;

@FunctionalInterface
public interface UseCaseExecutor<K extends AggregateId, C extends Command<K>, V extends View<K>> {

    WriteResult<K, V> execute(C command) throws WriteUseCaseException;
}
