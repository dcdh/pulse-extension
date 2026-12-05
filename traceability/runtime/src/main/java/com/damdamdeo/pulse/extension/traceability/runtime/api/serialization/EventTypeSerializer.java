package com.damdamdeo.pulse.extension.traceability.runtime.api.serialization;

import com.damdamdeo.pulse.extension.core.event.EventType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public class EventTypeSerializer extends StdSerializer<EventType> {

    public EventTypeSerializer() {
        super(EventType.class);
    }

    @Override
    public void serialize(final EventType value, final JsonGenerator gen, final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(context);
        gen.writeString(value.type());
    }
}
