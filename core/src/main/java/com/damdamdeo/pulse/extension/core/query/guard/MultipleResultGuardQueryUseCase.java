package com.damdamdeo.pulse.extension.core.query.guard;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;

import java.util.Objects;

public abstract class MultipleResultGuardQueryUseCase<A extends AggregateId, I extends Input, V extends View<A>, R extends MultipleResult<A, V>>
        extends GuardQueryUseCase<A, I, V, R> implements MultipleResultQueryUseCase<A, I, V, R> {

    final MultipleResultQueryUseCase<A, I, V, R> decorated;

    public MultipleResultGuardQueryUseCase(final ExecutionContextProvider executionContextProvider,
                                           final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                                           final ExecutedByResolver executedByResolver,
                                           final MultipleResultQueryUseCase<A, I, V, R> decorated, TraceAppender traceAppender) {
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
