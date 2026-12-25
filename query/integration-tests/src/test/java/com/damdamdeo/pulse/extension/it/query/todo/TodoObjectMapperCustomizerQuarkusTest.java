package com.damdamdeo.pulse.extension.it.query.todo;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.query.TodoChecklistProjection;
import com.damdamdeo.pulse.extension.core.query.TodoProjection;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class TodoObjectMapperCustomizerQuarkusTest {

    @Inject
    ObjectMapper objectMapper;

    @Test
    void shouldRoundTripProjectionThroughJson() throws JacksonException {
        // Given
        final TodoProjection projection = new TodoProjection(ProjectionId.from(TodoId.USER_1_TODO_1),
                new Description("Description confidentielle"), Status.IN_PROGRESS, true,
                List.of(new TodoChecklistProjection(TodoChecklistId.USER_1_TODO_1_1,
                        new Description("Checklist"), List.of())),
                new Owner(UserId.USER_2), List.of());

        // When
        final String json = objectMapper.writeValueAsString(projection);
        final TodoProjection restored = objectMapper.readValue(json, TodoProjection.class);
        final JsonNode description = objectMapper.readTree(json).get("description");

        // Then
        assertAll(
                () -> assertEquals(projection, restored),
                () -> assertTrue(description.path("description_encrypted").isTextual()),
                () -> assertFalse(description.has("description")),
                () -> assertFalse(json.contains(projection.description().description())));
    }

}
