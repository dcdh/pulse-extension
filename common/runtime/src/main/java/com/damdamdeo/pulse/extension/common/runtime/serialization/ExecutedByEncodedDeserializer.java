package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

public final class ExecutedByEncodedDeserializer extends StdDeserializer<ExecutedByEncoded> {

    public ExecutedByEncodedDeserializer() {
        super(ExecutedByEncoded.class);
    }

    @Override
    public ExecutedByEncoded deserialize(final JsonParser p,
                                         final DeserializationContext ctxt) throws JacksonException {
        return new ExecutedByEncoded(p.getValueAsString());
    }
}
