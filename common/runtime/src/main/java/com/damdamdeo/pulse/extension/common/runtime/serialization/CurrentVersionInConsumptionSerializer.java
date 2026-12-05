package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.consumer.CurrentVersionInConsumption;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class CurrentVersionInConsumptionSerializer extends StdSerializer<CurrentVersionInConsumption> {

    public CurrentVersionInConsumptionSerializer() {
        super(CurrentVersionInConsumption.class);
    }

    @Override
    public void serialize(final CurrentVersionInConsumption value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        gen.writeNumber(value.version());
    }
}
