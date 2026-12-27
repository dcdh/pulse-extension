package com.damdamdeo.pulse.extension.core;

import java.util.List;

public interface View<A extends AggregateId> {

    ViewId<A> id();

    List<String> actions();
}
