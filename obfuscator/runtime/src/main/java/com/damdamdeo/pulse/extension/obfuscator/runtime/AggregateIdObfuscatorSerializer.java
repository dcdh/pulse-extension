package com.damdamdeo.pulse.extension.obfuscator.runtime;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.obfuscator.Obfuscator;
import com.damdamdeo.pulse.extension.core.obfuscator.UnableToObfuscateException;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public class AggregateIdObfuscatorSerializer extends StdSerializer<AggregateId> {

    private final Obfuscator obfuscator;

    public AggregateIdObfuscatorSerializer(final Obfuscator obfuscator) {
        super(AggregateId.class);
        this.obfuscator = Objects.requireNonNull(obfuscator);
    }

    @Override
    public void serialize(final AggregateId aggregateId,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(aggregateId);
        try {
            gen.writeString(obfuscator.obfuscate(aggregateId.id()));
        } catch (final UnableToObfuscateException exception) {
            throw DatabindException.from(gen, "Unable to obfuscate AggregateId", exception);
        }
    }
}
