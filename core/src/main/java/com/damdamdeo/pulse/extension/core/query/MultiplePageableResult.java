package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.pagination.Page;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public record MultiplePageableResult<A extends AggregateId, P extends Projection<A, T>, T extends Checkable>(Page<P> projectionsParPage)
        implements Result<A, P, T> {

    public MultiplePageableResult {
        Objects.requireNonNull(projectionsParPage);
    }

    @Override
    public Set<ProjectionId<A>> projectionIds() {
        return projectionsParPage.content()
                .stream()
                .map(Projection::id)
                .collect(Collectors.toSet());
    }

    @Override
    public List<P> projections() {
        return projectionsParPage.content();
    }

    public boolean hasNext() {
        return projectionsParPage.hasNext();
    }
}
