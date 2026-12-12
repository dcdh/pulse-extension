package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.AggregateVersion;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

import java.util.Objects;

public class AggregateVersionDeserializer extends StdDeserializer<AggregateVersion> {

    public AggregateVersionDeserializer() {
        super(AggregateVersion.class);
    }

    @Override
    public AggregateVersion deserialize(final JsonParser p,
                                        final DeserializationContext ctxt) throws JacksonException {
        Objects.requireNonNull(p);
        Objects.requireNonNull(ctxt);
        return new AggregateVersion(p.getIntValue());
    }
}
