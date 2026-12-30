package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.event.Identifiable;

public interface MultipleResultQueryUseCase<A extends Identifiable, I extends Input, V extends View<A>, R extends MultipleResult<A, V>>
        extends QueryUseCase<A, I, V, R> {

    R execute(final I input) throws QueryUseCaseException;
}
