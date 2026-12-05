package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.event.StoredAt;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public final class StoredAtSerializer extends StdSerializer<StoredAt> {

    public StoredAtSerializer() {
        super(StoredAt.class);
    }

    @Override
    public void serialize(final StoredAt value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.at().toString());
    }
}
