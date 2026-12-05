package com.damdamdeo.pulse.extension.query.runtime.serialization;

import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public class ProjectionIdSerializer extends StdSerializer<ProjectionId<?>> {

    public ProjectionIdSerializer() {
        super(ProjectionId.class, false);
    }

    @Override
    public void serialize(final ProjectionId<?> value, final JsonGenerator gen, final SerializationContext context) throws JacksonException {
        gen.writeStartObject();
        gen.writeStringProperty("id", value.id().id());
        gen.writeName("linkTo");
        context.findValueSerializer(value.linkTo().getClass())
                .serialize(value.linkTo(), gen, context);
        gen.writeEndObject();
    }
}
