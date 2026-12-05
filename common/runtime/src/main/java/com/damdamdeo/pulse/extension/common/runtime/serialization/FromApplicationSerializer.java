package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.consumer.FromApplication;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class FromApplicationSerializer extends StdSerializer<FromApplication> {

    public FromApplicationSerializer() {
        super(FromApplication.class);
    }

    @Override
    public void serialize(final FromApplication value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.name());
    }
}
