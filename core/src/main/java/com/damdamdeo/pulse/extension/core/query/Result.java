package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;

import java.util.List;
import java.util.Set;

public sealed interface Result<A extends Identifiable, V extends View<A>>
        permits SingleResult, MultipleResult, MultiplePageableResult {

    Set<ViewId<A>> projectionIds();

    List<V> views();
}
