package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.BelongsTo;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

import java.util.Objects;

public final class BelongsToDeserializer extends StdDeserializer<BelongsTo> {

    public BelongsToDeserializer() {
        super(BelongsTo.class);
    }

    @Override
    public BelongsTo deserialize(final JsonParser p,
                                 final DeserializationContext ctxt) throws JacksonException {
        Objects.requireNonNull(p);
        Objects.requireNonNull(ctxt);
        return new BelongsTo(p.getValueAsString());
    }
}
