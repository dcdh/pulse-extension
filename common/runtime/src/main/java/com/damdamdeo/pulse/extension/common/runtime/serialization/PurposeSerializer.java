package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.consumer.Purpose;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class PurposeSerializer extends StdSerializer<Purpose> {

    public PurposeSerializer() {
        super(Purpose.class);
    }

    @Override
    public void serialize(final Purpose value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.name());
    }
}
