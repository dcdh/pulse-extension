package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.event.VersionizedEvent;

import java.util.List;
import java.util.Objects;

public record WriteResult<K extends AggregateId, V extends View<K>>(V view, K id, List<VersionizedEvent<K>> events) {

    public WriteResult {
        Objects.requireNonNull(view);
        Objects.requireNonNull(id);
        Objects.requireNonNull(events);
    }
}
