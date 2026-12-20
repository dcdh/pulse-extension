package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;

public interface MultipleResultQueryUseCase<A extends AggregateId, I extends Input, P extends Projection<A, T>, R extends MultipleResult<A, P, T>, T extends Checkable>
        extends QueryUseCase<A, I, P, R, T> {

    R execute(final I input) throws QueryUseCaseException;
}
