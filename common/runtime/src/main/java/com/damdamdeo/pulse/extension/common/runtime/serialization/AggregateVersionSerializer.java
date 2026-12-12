package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.AggregateVersion;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public class AggregateVersionSerializer extends StdSerializer<AggregateVersion> {

    public AggregateVersionSerializer() {
        super(AggregateVersion.class);
    }

    @Override
    public void serialize(final AggregateVersion value, final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(context);
        gen.writeNumber(value.version());
    }
}
