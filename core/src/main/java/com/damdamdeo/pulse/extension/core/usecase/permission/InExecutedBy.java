package com.damdamdeo.pulse.extension.core.usecase.permission;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.UnableToResolveException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseExceptionCode;

import java.util.Objects;
import java.util.Set;

public final class InExecutedBy<K extends AggregateId, C extends Command<K>> implements CompositePermission<K, C> {

    @Override
    public boolean allow(final K aggregateId, final C command, final PermissionExecutionContext permissionExecutionContext) throws WriteUseCaseException {
        Objects.requireNonNull(aggregateId);
        Objects.requireNonNull(command);
        Objects.requireNonNull(permissionExecutionContext);
        try {
            final ExecutionContext executionContext = permissionExecutionContext.executionContextProvider().provide();
            final Set<AggregateId> uncompounded = permissionExecutionContext.aggregateIdDecomposer().unCompound(aggregateId);
            final Set<ExecutedBy> executedByEligibles = permissionExecutionContext.executedByResolver().resolve(uncompounded);
            return executedByEligibles.contains(executionContext.executedBy());
        } catch (final UnableToResolveException exception) {
            throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }

    @Override
    public boolean allow(final C command, final PermissionExecutionContext permissionExecutionContext) throws WriteUseCaseException {
        Objects.requireNonNull(command);
        Objects.requireNonNull(permissionExecutionContext);
        return false;
    }
}
