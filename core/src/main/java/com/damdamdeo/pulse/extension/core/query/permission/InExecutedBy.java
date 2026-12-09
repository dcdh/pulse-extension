package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.consumer.AnyAggregateId;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseExceptionCode;
import com.damdamdeo.pulse.extension.core.query.UnableToResolveException;

import java.util.Objects;
import java.util.Set;

public final class InExecutedBy<A extends AggregateId> implements CompositePermission<A> {

    @Override
    public boolean allow(final ProjectionId<A> projectionId, final PermissionExecutionContext permissionExecutionContext)
            throws QueryUseCaseException {
        Objects.requireNonNull(projectionId);
        Objects.requireNonNull(permissionExecutionContext);
        try {
            final ExecutionContext executionContext = permissionExecutionContext.executionContextProvider().provide();
            final Set<AggregateId> uncompounded = permissionExecutionContext.aggregateIdDecomposer().unCompound(
                    AnyAggregateId.from(projectionId.linkTo()));
            final Set<ExecutedBy> executedByEligibles = permissionExecutionContext.executedByResolver().resolve(uncompounded);
            return executedByEligibles.contains(executionContext.executedBy());
        } catch (final UnableToResolveException exception) {
            throw new QueryUseCaseException(exception, QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }
}
