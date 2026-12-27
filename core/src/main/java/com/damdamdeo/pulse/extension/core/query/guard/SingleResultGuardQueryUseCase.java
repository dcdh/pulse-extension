package com.damdamdeo.pulse.extension.core.query.guard;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;

import java.util.Objects;

public abstract class SingleResultGuardQueryUseCase<A extends AggregateId, I extends Input, V extends View<A>, R extends SingleResult<A, V>> extends GuardQueryUseCase<A, I, V, R>
        implements SingleResultQueryUseCase<A, I, V, R> {

    final SingleResultQueryUseCase<A, I, V, R> decorated;

    public SingleResultGuardQueryUseCase(final ExecutionContextProvider executionContextProvider,
                                         final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                                         final ExecutedByResolver executedByResolver,
                                         final SingleResultQueryUseCase<A, I, V, R> decorated, TraceAppender traceAppender) {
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

