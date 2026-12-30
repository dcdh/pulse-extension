package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public record SingleResult<A extends Identifiable, V extends View<A>>(V view) implements Result<A, V> {

    public SingleResult {
        Objects.requireNonNull(view);
    }

    @Override
    public Set<ViewId<A>> projectionIds() {
        return Set.of(view.id());
    }

    @Override
    public List<V> views() {
        return List.of(view);
    }
}
