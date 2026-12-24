package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;

public interface Projection<A extends AggregateId> extends View {

    ProjectionId<A> id();
}
