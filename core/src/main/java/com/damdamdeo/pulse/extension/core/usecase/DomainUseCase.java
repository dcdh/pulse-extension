package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;

public interface DomainUseCase<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable> {

    Handled<A, T, K> execute(C command) throws DomainUseCaseException;

    List<Permission<K, C>> permissions();
}
