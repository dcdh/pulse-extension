package com.damdamdeo.pulse.extension.core.usecase.permission;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseException;

public sealed interface Permission<K extends AggregateId, C extends Command<K>> permits CompositePermission {

    boolean allow(K aggregateId, C command, PermissionExecutionContext permissionExecutionContext) throws DomainUseCaseException;

    boolean allow(C command, PermissionExecutionContext permissionExecutionContext) throws DomainUseCaseException;
}
