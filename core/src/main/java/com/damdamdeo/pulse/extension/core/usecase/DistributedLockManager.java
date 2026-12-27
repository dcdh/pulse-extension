package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;

public interface DistributedLockManager {

    <K extends AggregateId, C extends Command<K>, V extends View<K>> WriteResult<K, V> executeWithLock(
            C command, UseCaseExecutor<K, C, V> useCaseExecutor) throws LockingException, WriteUseCaseException;
}
