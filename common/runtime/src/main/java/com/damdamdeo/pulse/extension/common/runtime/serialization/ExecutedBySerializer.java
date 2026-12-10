package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public final class ExecutedBySerializer extends StdSerializer<ExecutedBy> {

    public ExecutedBySerializer() {
        super(ExecutedBy.class);
    }

    @Override
    public void serialize(final ExecutedBy value, final JsonGenerator gen, final SerializationContext ctxt) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(ctxt);
        gen.writeString(value.value());
    }
}
