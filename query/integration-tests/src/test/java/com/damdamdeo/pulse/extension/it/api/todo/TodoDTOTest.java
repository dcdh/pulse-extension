package com.damdamdeo.pulse.extension.it.api.todo;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.it.query.todo.TodoObjectMapperCustomizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class TodoDTOTest {

    // language=json
    private static final String JSON = """
            {
              "todoId": "U000001-T000001",
              "description": "Description publique",
              "status": "DONE",
              "important": true,
              "inProgress": false,
              "ownerId": "U000001"
            }
            """;

    private final ObjectMapper objectMapper = TodoObjectMapperCustomizer.internal(JsonMapper.builder());

    @Mock
    ExecutionContext executionContext;

    @Test
    void shouldRoundTripDtoWithPlainDescriptionDespiteSensitiveMixin() throws JacksonException {
        // Given
        final TodoView todoView = TodoView.newBuilder().with(new Todo() {
            @Override
            public TodoId todoId() {
                return TodoId.USER_1_TODO_1;
            }

            @Override
            public Description description() {
                return new Description("Description publique");
            }

            @Override
            public Status status() {
                return Status.DONE;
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
        }).build(executionContext);
        final TodoDTO dto = new TodoDTO(todoView);

        // When
        final String json = objectMapper.writeValueAsString(dto);
        final TodoDTO restored = objectMapper.readValue(json, TodoDTO.class);

        // Then
        assertAll(
                () -> JSONAssert.assertEquals(JSON, json, JSONCompareMode.STRICT),
                () -> assertEquals(dto, restored),
                () -> assertEquals(todoView.description(), dto.description()));
    }
}
