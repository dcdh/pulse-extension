package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.event.EventType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

public final class EventTypeDeserializer extends StdDeserializer<EventType> {

    public EventTypeDeserializer() {
        super(EventType.class);
    }

    @Override
    public EventType deserialize(final JsonParser p,
                                 final DeserializationContext ctxt) throws JacksonException {
        return new EventType(p.getValueAsString());
    }
}
