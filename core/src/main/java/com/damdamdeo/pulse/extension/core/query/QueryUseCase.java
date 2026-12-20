package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;
import com.damdamdeo.pulse.extension.core.traceability.TraceabilityDetails;

import java.util.List;

public interface QueryUseCase<A extends AggregateId, I extends Input, P extends Projection<A, T>, R extends Result<A, P, T>, T extends Checkable> {

    List<Permission<A>> permissions();

    default TraceabilityDetails traceabilityDetails() {
        return TraceabilityDetails.DETAILS_WHEN_AVAILABLE_OTHERWISE_INVOLVED_ONLY;
    }
}
