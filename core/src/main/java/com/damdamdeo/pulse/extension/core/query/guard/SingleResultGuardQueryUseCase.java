package com.damdamdeo.pulse.extension.core.query.guard;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;

import java.util.Objects;

public abstract class SingleResultGuardQueryUseCase<A extends AggregateId, I extends Input, P extends Projection<A, T>, R extends SingleResult<A, P, T>, T extends Checkable> extends GuardQueryUseCase<A, I, P, R, T>
        implements SingleResultQueryUseCase<A, I, P, R, T> {

    final SingleResultQueryUseCase<A, I, P, R, T> decorated;

    public SingleResultGuardQueryUseCase(final ExecutionContextProvider executionContextProvider,
                                         final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                                         final ExecutedByResolver executedByResolver,
                                         final SingleResultQueryUseCase<A, I, P, R, T> decorated, TraceAppender traceAppender) {
        super(executionContextProvider, backendUserVisibilityRolesProvider, executedByResolver, decorated, traceAppender);
        this.decorated = Objects.requireNonNull(decorated);
    }

    @Override
    public final R execute(final I input) throws QueryUseCaseException {
        Objects.requireNonNull(input);
        return internalExecution(new QueryCallable<R>() {

            @Override
            public R execute() throws QueryUseCaseException {
                return decorated.execute(input);
            }
        }, input);
    }
}

