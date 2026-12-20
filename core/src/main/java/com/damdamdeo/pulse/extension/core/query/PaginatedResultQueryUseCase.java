package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;

public interface PaginatedResultQueryUseCase<A extends AggregateId, I extends Input, P extends Projection<A, T>, R extends MultiplePageableResult<A, P, T>, T extends Checkable>
        extends QueryUseCase<A, I, P, R, T> {

    R execute(final I input, final Pagination pagination) throws QueryUseCaseException;
}
