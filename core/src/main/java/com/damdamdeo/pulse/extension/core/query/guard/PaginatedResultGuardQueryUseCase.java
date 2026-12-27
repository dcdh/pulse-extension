package com.damdamdeo.pulse.extension.core.query.guard;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;

import java.util.Objects;

public abstract class PaginatedResultGuardQueryUseCase<A extends AggregateId, I extends Input, V extends View<A>, R extends MultiplePageableResult<A, V>>
        extends GuardQueryUseCase<A, I, V, R> implements PaginatedResultQueryUseCase<A, I, V, R> {

    final PaginatedResultQueryUseCase<A, I, V, R> decorated;

    public PaginatedResultGuardQueryUseCase(final ExecutionContextProvider executionContextProvider,
                                            final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                                            final ExecutedByResolver executedByResolver,
                                            final PaginatedResultQueryUseCase<A, I, V, R> decorated, TraceAppender traceAppender) {
        super(executionContextProvider, backendUserVisibilityRolesProvider, executedByResolver, decorated, traceAppender);
        this.decorated = Objects.requireNonNull(decorated);
    }

    @Override
    public final R execute(final I input, final Pagination pagination) throws QueryUseCaseException {
        Objects.requireNonNull(input);
        Objects.requireNonNull(pagination);
        return internalExecution(new QueryCallable<R>() {
            @Override
            public R execute() throws QueryUseCaseException {
                return decorated.execute(input, pagination);
            }
        }, input);
    }
}
