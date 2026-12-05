package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.SequenceNumber;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

public class SequenceNumberDeserializer extends StdDeserializer<SequenceNumber> {

    protected SequenceNumberDeserializer() {
        super(SequenceNumber.class);
    }

    @Override
    public SequenceNumber deserialize(final JsonParser p,
                                      final DeserializationContext ctxt) throws JacksonException {
        return new SequenceNumber(p.getValueAsString());
    }
}
