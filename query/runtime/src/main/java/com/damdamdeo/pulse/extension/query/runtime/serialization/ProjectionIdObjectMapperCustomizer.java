package com.damdamdeo.pulse.extension.query.runtime.serialization;

import com.damdamdeo.pulse.extension.core.ViewId;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.enterprise.context.ApplicationScoped;
import tools.jackson.databind.json.JsonMapper;

@ApplicationScoped
public class ProjectionIdObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        builder.addMixIn(ViewId.class, ProjectionIdMixin.class);
    }
}
