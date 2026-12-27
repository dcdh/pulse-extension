package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;

public interface MultipleResultQueryUseCase<A extends AggregateId, I extends Input, V extends View<A>, R extends MultipleResult<A, V>>
        extends QueryUseCase<A, I, V, R> {

    R execute(final I input) throws QueryUseCaseException;
}
