package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.event.Event;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;

public interface EventHandler<A extends AggregateId, E extends Event<A>> {

    void on(E event, ExecutedBy executedBy);
}
