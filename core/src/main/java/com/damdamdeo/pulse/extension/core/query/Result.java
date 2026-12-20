package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;

import java.util.List;
import java.util.Set;

public sealed interface Result<A extends AggregateId, P extends Projection<A, T>, T extends Checkable>
        permits SingleResult, MultipleResult, MultiplePageableResult {

    Set<ProjectionId<A>> projectionIds();

    List<P> projections();
}
