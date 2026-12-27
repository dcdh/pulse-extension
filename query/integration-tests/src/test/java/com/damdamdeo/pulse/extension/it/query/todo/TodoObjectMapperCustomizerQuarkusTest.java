package com.damdamdeo.pulse.extension.it.query.todo;

import com.damdamdeo.pulse.extension.core.*;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@QuarkusTest
class TodoObjectMapperCustomizerQuarkusTest {

    @Inject
    ObjectMapper objectMapper;

    @Test
    void shouldRoundTripProjectionThroughJson() throws JacksonException {
        // Given
        final TodoView todoView = TodoView.newBuilder().with(new Todo() {
            @Override
            public TodoId todoId() {
                return TodoId.USER_1_TODO_1;
            }

            @Override
            public Description description() {
                return new Description("Description confidentielle");
            }

            @Override
            public Status status() {
                return Status.IN_PROGRESS;
            }

            @Override
            public boolean important() {
                return true;
            }

            @Override
            public boolean isInProgress() {
                return false;
            }

            @Override
            public Owner owner() {
                return Owner.USER_1;
            }
        }).build(mock(ExecutionContext.class));

        // When
        final String json = objectMapper.writeValueAsString(todoView);
        final TodoView restored = objectMapper.readValue(json, TodoView.class);
        final JsonNode description = objectMapper.readTree(json).get("description");

        // Then
        assertAll(
                () -> assertEquals(todoView, restored),
                () -> assertTrue(description.path("description_encrypted").isString()),
                () -> assertFalse(description.has("description")),
                () -> assertFalse(json.contains(todoView.description().description())));
    }

}
