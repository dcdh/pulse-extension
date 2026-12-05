package com.damdamdeo.pulse.extension.traceability.runtime.api.serialization;

import com.damdamdeo.pulse.extension.core.traceability.ExecutedAt;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public class ExecutedAtSerializer extends StdSerializer<ExecutedAt> {

    public ExecutedAtSerializer() {
        super(ExecutedAt.class);
    }

    @Override
    public void serialize(final ExecutedAt value, final JsonGenerator gen, final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(context);
        context.findValueSerializer(value.at().getClass())
                .serialize(value.at(), gen, context);
    }
}
