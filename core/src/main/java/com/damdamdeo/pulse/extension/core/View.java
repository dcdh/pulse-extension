package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.event.Identifiable;

import java.util.List;

public interface View<A extends Identifiable> {

    ViewId<A> id();

    List<String> actions();
}
