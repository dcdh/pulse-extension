package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.UnauthorizedException;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.guard.QueryCallable;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;
import com.damdamdeo.pulse.extension.core.traceability.ExecutionStatus;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppenderException;
import com.damdamdeo.pulse.extension.core.traceability.TraceabilityDetails;

import java.util.List;
import java.util.Objects;

public abstract class GuardQueryUseCase<A extends AggregateId, I extends Input, P extends Projection<A, T>, R extends Result<A, P, T>, T extends Checkable> implements QueryUseCase<A, I, P, R, T> {

    private final ExecutionContextProvider executionContextProvider;
    private final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider;
    private final ExecutedByResolver executedByResolver;
    private final AggregateIdDecomposer aggregateIdDecomposer;
    private final QueryUseCase<A, I, P, R, T> decorated;
    private final TraceAppender traceAppender;

    public GuardQueryUseCase(final ExecutionContextProvider executionContextProvider,
                             final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                             final ExecutedByResolver executedByResolver,
                             final QueryUseCase<A, I, P, R, T> decorated,
                             final TraceAppender traceAppender) {
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
        this.backendUserVisibilityRolesProvider = Objects.requireNonNull(backendUserVisibilityRolesProvider);
        this.executedByResolver = Objects.requireNonNull(executedByResolver);
        this.aggregateIdDecomposer = new AggregateIdDecomposer();
        this.decorated = Objects.requireNonNull(decorated);
        this.traceAppender = Objects.requireNonNull(traceAppender);
    }

    protected final R internalExecution(final QueryCallable<R> queryCallable, final Input input) throws QueryUseCaseException {
        Objects.requireNonNull(queryCallable);
        Objects.requireNonNull(input);
        final List<Permission<A>> permissions = decorated.permissions();
        final PermissionExecutionContext context = new PermissionExecutionContext(executionContextProvider,
                backendUserVisibilityRolesProvider, executedByResolver, aggregateIdDecomposer);
        try {
            final R result = queryCallable.execute();
            boolean allow = false;
            for (final Permission<A> permission : permissions) {
                boolean matchOnAllAggregates = true;
                for (final ProjectionId<A> projectionId : result.projectionIds()) {
                    if (!permission.allow(projectionId, context)) {
                        matchOnAllAggregates = false;
                        break;
                    }
                }
                if (matchOnAllAggregates) {
                    allow = true;
                    break;
                }
            }
            if (allow) {
                traceAppender.append(input, result.projections(), ExecutionStatus.SUCCESS,
                        decorated.traceabilityDetails());
                return result;
            } else {
                traceAppender.append(input, result.projections(), ExecutionStatus.FAILED_UNAUTHORIZED,
                        decorated.traceabilityDetails());
                throw new QueryUseCaseException(new UnauthorizedException());
            }
        } catch (final TraceAppenderException exception) {
            throw new QueryUseCaseException(exception, QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }

    @Override
    public List<Permission<A>> permissions() {
        return decorated.permissions();
    }

    @Override
    public TraceabilityDetails traceabilityDetails() {
        return decorated.traceabilityDetails();
    }
}
