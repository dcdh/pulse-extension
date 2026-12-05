package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.SequenceNumber;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class SequenceNumberSerializer extends StdSerializer<SequenceNumber> {

    public SequenceNumberSerializer() {
        super(SequenceNumber.class);
    }

    @Override
    public void serialize(final SequenceNumber value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.number());
    }
}
