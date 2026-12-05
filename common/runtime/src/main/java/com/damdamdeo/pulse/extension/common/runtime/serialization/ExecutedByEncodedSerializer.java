package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public final class ExecutedByEncodedSerializer extends StdSerializer<ExecutedByEncoded> {

    public ExecutedByEncodedSerializer() {
        super(ExecutedByEncoded.class);
    }

    @Override
    public void serialize(final ExecutedByEncoded value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.encoded());
    }
}
