package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;

public interface WriteUseCase<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable, V extends View<K>> {

    WriteResult<K, V> execute(C command) throws WriteUseCaseException;

    List<Permission<K, C>> permissions();
}
