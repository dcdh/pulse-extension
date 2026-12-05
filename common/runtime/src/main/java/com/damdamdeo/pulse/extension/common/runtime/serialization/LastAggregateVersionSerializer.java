package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.LastAggregateVersion;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class LastAggregateVersionSerializer extends StdSerializer<LastAggregateVersion> {

    public LastAggregateVersionSerializer() {
        super(LastAggregateVersion.class);
    }

    @Override
    public void serialize(final LastAggregateVersion value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeNumber(value.version());
    }
}
