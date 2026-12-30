package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;

public interface PaginatedResultQueryUseCase<A extends Identifiable, I extends Input, V extends View<A>, R extends MultiplePageableResult<A, V>>
        extends QueryUseCase<A, I, V, R> {

    R execute(final I input, final Pagination pagination) throws QueryUseCaseException;
}
