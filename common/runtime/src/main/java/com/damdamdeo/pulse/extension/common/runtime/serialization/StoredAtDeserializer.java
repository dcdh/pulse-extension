package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.event.StoredAt;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.ext.javatime.deser.InstantDeserializer;

public final class StoredAtDeserializer extends StdDeserializer<StoredAt> {

    public StoredAtDeserializer() {
        super(StoredAt.class);
    }

    @Override
    public StoredAt deserialize(final JsonParser p,
                                final DeserializationContext ctxt) throws JacksonException {
        return new StoredAt(InstantDeserializer.INSTANT.deserialize(p, ctxt));
    }
}
