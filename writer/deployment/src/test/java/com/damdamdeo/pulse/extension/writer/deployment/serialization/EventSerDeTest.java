package com.damdamdeo.pulse.extension.writer.deployment.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.BusinessMapper;
import com.damdamdeo.pulse.extension.core.Owner;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.command.TodoItem;
import com.damdamdeo.pulse.extension.core.event.MultipleTodoItemsAdded;
import com.damdamdeo.pulse.extension.core.event.NewTodoCreated;
import com.damdamdeo.pulse.extension.core.event.TodoMarkedAsDone;
import com.damdamdeo.pulse.extension.writer.deployment.AbstractWriterTest;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;

class EventSerDeTest extends AbstractWriterTest {

    final Logger LOGGER = Logger.getLogger(EventSerDeTest.class.getName());

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties");

    @Inject
    @BusinessMapper
    ObjectMapper objectMapper;

    private final String listOfTodos =
            // language=json
            """
                    {
                      "todoItems": [
                        {
                          "id": {
                            "todoId": {
                              "userId": {
                                "sequence": "000001"
                              },
                              "sequence": "000001"
                            },
                            "sequence": "000001"
                          },
                          "description": "IMPORTANT: pulse extension development"
                        },
                        {
                          "id": {
                            "todoId": {
                              "userId": {
                                "sequence": "000001"
                              },
                              "sequence": "000001"
                            },
                            "sequence": "000002"
                          },
                          "description": "Implement Projection feature"
                        },
                        {
                          "id": {
                            "todoId": {
                              "userId": {
                                "sequence": "000001"
                              },
                              "sequence": "000001"
                            },
                            "sequence": "000003"
                          },
                          "description": "Organization vacancies"
                        },
                        {
                          "id": {
                            "todoId": {
                              "userId": {
                                "sequence": "000001"
                              },
                              "sequence": "000001"
                            },
                            "sequence": "000004"
                          },
                          "description": "Go see family"
                        }
                      ]
                    }
                    """;

    record EventWithTime(LocalDateTime createdAt) {

        EventWithTime {
            Objects.requireNonNull(createdAt);
        }
    }

    @Test
    void shouldSerializeTime() throws JsonProcessingException, JSONException {
        // Given
        final EventWithTime givenEventWithTime = new EventWithTime(LocalDateTime.of(2026, Month.MAY, 22, 23, 30, 8));

        // When
        final String serialized = objectMapper.writeValueAsString(givenEventWithTime);

        // language=json
        final String expected = """
                {
                  "createdAt":"2026-05-22T23:30:08"
                }
                """;
        JSONAssert.assertEquals(expected, serialized, JSONCompareMode.STRICT);
    }

    @Test
    void shouldSerializeSimpleTypes() throws JsonProcessingException, JSONException {
        // Given
        final NewTodoCreated givenNewTodoCreated = new NewTodoCreated("lorem ipsum", Owner.USER_1);

        // When
        final String serialized = objectMapper.writeValueAsString(givenNewTodoCreated);

        // Then
        // language=json
        final String expected = """
                {
                  "description":"lorem ipsum",
                  "owner": {
                    "id": {
                      "sequence": "000001"
                    }
                  }
                }
                """;
        LOGGER.info(serialized);
        JSONAssert.assertEquals(expected, serialized, JSONCompareMode.STRICT);
    }

    @Test
    void shouldDeserializeSimpleTypes() throws JsonProcessingException {
        // Given
        // language=json
        final String given = """
                {
                  "description":"lorem ipsum",
                  "owner": {
                    "id": {
                      "sequence": "000001"
                    }
                  }
                }
                """;

        // When
        final NewTodoCreated newTodoCreated = objectMapper.readValue(given, NewTodoCreated.class);

        // Then
        assertThat(newTodoCreated).isEqualTo(new NewTodoCreated("lorem ipsum", Owner.USER_1));
    }

    @Test
    void shouldSerializeListType() throws JsonProcessingException, JSONException {
        // Given
        final MultipleTodoItemsAdded givenMultipleTodoItemsAdded = new MultipleTodoItemsAdded(
                List.of(
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_1,
                                "IMPORTANT: pulse extension development"),
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_2,
                                "Implement Projection feature"),
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_3,
                                "Organization vacancies"),
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_4,
                                "Go see family")));

        // When
        final String serialized = objectMapper.writeValueAsString(givenMultipleTodoItemsAdded);

        // Then
        JSONAssert.assertEquals(listOfTodos, serialized, JSONCompareMode.STRICT);
    }

    @Test
    void shouldDeserializeListType() throws JsonProcessingException {
        // Given

        // When
        final MultipleTodoItemsAdded multipleTodoItemsAdded = objectMapper.readValue(listOfTodos, MultipleTodoItemsAdded.class);

        // Then
        assertThat(multipleTodoItemsAdded).isEqualTo(new MultipleTodoItemsAdded(
                List.of(
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_1,
                                "IMPORTANT: pulse extension development"),
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_2,
                                "Implement Projection feature"),
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_3,
                                "Organization vacancies"),
                        new TodoItem(TodoChecklistId.USER_1_TODO_1_4,
                                "Go see family"))));
    }

    @Test
    void shouldSerializeEmptyBean() throws JsonProcessingException, JSONException {
        // Given
        final TodoMarkedAsDone givenTodoMarkedAsDone = new TodoMarkedAsDone();

        // When
        final String serialized = objectMapper.writeValueAsString(givenTodoMarkedAsDone);

        // Then
        // language=json
        final String expected = "{}";
        JSONAssert.assertEquals(expected, serialized, JSONCompareMode.STRICT);
    }

    @Test
    void shouldDeserializeEmptyBean() throws JsonProcessingException {
        // Given
        // language=json
        final String given = "{}";

        // When
        final TodoMarkedAsDone todoMarkedAsDone = objectMapper.readValue(given, TodoMarkedAsDone.class);

        // Then
        assertThat(todoMarkedAsDone).isEqualTo(new TodoMarkedAsDone());
    }
}
