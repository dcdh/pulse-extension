package com.damdamdeo.pulse.extension.traceability.runtime.api.serialization;

import com.damdamdeo.pulse.extension.core.traceability.nboftimes.CommandUnauthorizedNbOfTimes;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

public class CommandUnauthorizedNbOfTimesSerializer extends StdSerializer<CommandUnauthorizedNbOfTimes> {

    public CommandUnauthorizedNbOfTimesSerializer() {
        super(CommandUnauthorizedNbOfTimes.class);
    }

    @Override
    public void serialize(final CommandUnauthorizedNbOfTimes value, final JsonGenerator gen, final SerializationContext context) throws JacksonException {
        Objects.requireNonNull(value);
        Objects.requireNonNull(gen);
        Objects.requireNonNull(context);
        gen.writeNumber(value.times());
    }
}
