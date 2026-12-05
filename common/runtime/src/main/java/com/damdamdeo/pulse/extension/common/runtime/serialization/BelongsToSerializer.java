package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.BelongsTo;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public final class BelongsToSerializer extends StdSerializer<BelongsTo> {

    public BelongsToSerializer() {
        super(BelongsTo.class);
    }

    @Override
    public void serialize(final BelongsTo value, final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(context);
        gen.writeString(value.id());
    }
}
