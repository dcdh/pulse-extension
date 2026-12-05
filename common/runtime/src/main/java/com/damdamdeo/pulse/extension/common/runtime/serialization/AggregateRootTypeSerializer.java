package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.AggregateRootType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class AggregateRootTypeSerializer extends StdSerializer<AggregateRootType> {

    public AggregateRootTypeSerializer() {
        super(AggregateRootType.class);
    }

    @Override
    public void serialize(final AggregateRootType value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.type());
    }
}
