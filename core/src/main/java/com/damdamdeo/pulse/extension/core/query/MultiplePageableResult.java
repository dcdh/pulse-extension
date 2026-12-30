package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.pagination.Page;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public record MultiplePageableResult<A extends Identifiable, V extends View<A>>(Page<V> projectionsParPage)
        implements Result<A, V> {

    public MultiplePageableResult {
        Objects.requireNonNull(projectionsParPage);
    }

    @Override
    public Set<ViewId<A>> projectionIds() {
        return projectionsParPage.content()
                .stream()
                .map(View::id)
                .collect(Collectors.toSet());
    }

    @Override
    public List<V> views() {
        return projectionsParPage.content();
    }

    public boolean hasNext() {
        return projectionsParPage.hasNext();
    }
}
