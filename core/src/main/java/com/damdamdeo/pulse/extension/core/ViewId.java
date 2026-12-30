package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.event.Identifiable;
import org.apache.commons.lang3.Validate;

import java.util.Objects;

public record ViewId<A extends Identifiable>(Identifiable id, A linkTo) {

    public ViewId {
        Objects.requireNonNull(id);
        Objects.requireNonNull(linkTo);
    }

    public static <A extends Identifiable> ViewId<A> from(final A id) {
        Objects.requireNonNull(id);
        return new ViewId<>(id, id);
    }

    public static <A extends Identifiable> ViewId<A> from(final Identifiable id, final A linkTo) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(linkTo);
        Validate.validState(id.id().startsWith(linkTo.id()));
        return new ViewId<>(id, linkTo);
    }
}
