package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public final class OwnedBySerializer extends StdSerializer<OwnedBy> {

    public OwnedBySerializer() {
        super(OwnedBy.class);
    }

    @Override
    public void serialize(final OwnedBy value, final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(context);
        gen.writeString(value.id());
    }
}
