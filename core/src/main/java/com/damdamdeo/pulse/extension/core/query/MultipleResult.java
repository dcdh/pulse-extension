package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public record MultipleResult<A extends AggregateId, P extends Projection<A, T>, T extends Checkable>(
        List<P> projections) implements Result<A, P, T> {

    public MultipleResult {
        Objects.requireNonNull(projections);
    }

    @Override
    public Set<ProjectionId<A>> projectionIds() {
        return projections.stream()
                .map(Projection::id)
                .collect(Collectors.toSet());
    }
}
