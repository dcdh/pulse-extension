package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

import java.util.Objects;

public final class OwnedByDeserializer extends StdDeserializer<OwnedBy> {

    public OwnedByDeserializer() {
        super(OwnedBy.class);
    }

    @Override
    public OwnedBy deserialize(final JsonParser p,
                               final DeserializationContext ctxt) throws JacksonException {
        Objects.requireNonNull(p);
        Objects.requireNonNull(ctxt);
        return new OwnedBy(p.getValueAsString());
    }
}
