package com.damdamdeo.pulse.extension.query.runtime.serialization;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = ProjectionIdSerializer.class)
@JsonDeserialize(using = ProjectionIdDeserializer.class)
public abstract class ProjectionIdMixin {
}
