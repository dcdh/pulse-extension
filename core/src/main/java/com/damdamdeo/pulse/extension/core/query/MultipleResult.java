package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public record MultipleResult<A extends Identifiable, V extends View<A>>(List<V> views) implements Result<A, V> {

    public MultipleResult {
        Objects.requireNonNull(views);
    }

    @Override
    public Set<ViewId<A>> projectionIds() {
        return views.stream()
                .map(View::id)
                .collect(Collectors.toSet());
    }
}
