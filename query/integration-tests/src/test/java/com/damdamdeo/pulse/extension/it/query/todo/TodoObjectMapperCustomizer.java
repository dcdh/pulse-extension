package com.damdamdeo.pulse.extension.it.query.todo;

import com.damdamdeo.pulse.extension.core.Description;
import com.damdamdeo.pulse.extension.core.query.TodoProjection;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.Sensitive;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import jakarta.inject.Singleton;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.Objects;

@Singleton
public class TodoObjectMapperCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        internal(builder);
    }

    public static ObjectMapper internal(final JsonMapper.Builder builder) {
        Objects.requireNonNull(builder);
        builder.addMixIn(Description.class, DescriptionMixin.class)
                .addMixIn(TodoProjection.class, TodoProjectionMixin.class);
        return builder.build();
    }

    public abstract static class TodoProjectionMixin {

        @JsonIgnore
        public abstract boolean isInProgress();
    }

    public record DescriptionMixin(@Sensitive String description) {
    }
}
