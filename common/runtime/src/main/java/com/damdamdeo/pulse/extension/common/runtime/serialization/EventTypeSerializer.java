package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.event.EventType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public final class EventTypeSerializer extends StdSerializer<EventType> {

    public EventTypeSerializer() {
        super(EventType.class);
    }

    @Override
    public void serialize(final EventType value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeString(value.type());
    }
}
