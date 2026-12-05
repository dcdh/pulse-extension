package com.damdamdeo.pulse.extension.writer.deployment.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.BusinessMapper;
import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.writer.deployment.AbstractWriterTest;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;

class AggregateRootSerDeTest {

    final Logger LOGGER = Logger.getLogger(AggregateRootSerDeTest.class.getName());

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class,
                    AbstractWriterTest.InMemoryTodoRepository.class))
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .withConfigurationResource("application.properties");

    @Inject
    @BusinessMapper
    ObjectMapper objectMapper;

    // language=json
    private final String TODO = """
            {
              "id": {
                "userId": {
                  "sequence": "000001"
                },
                "sequence": "000001"
              },
              "description": {
                "description": "lorem ipsum"
              },
              "status": "IN_PROGRESS",
              "important": false,
              "owner": {
                "id": {
                  "sequence": "000001"
                }
              },
              "nullableField": null,
              "belongsTo": "U000001",
              "ownedBy": "U000001"
            }
            """;

    @Test
    void shouldSerializedTodo() throws JacksonException, JSONException {
        // Given
        final TodoAggregateRoot givenTodo = new TodoAggregateRoot(
                TodoId.USER_1_TODO_1,
                new Description("lorem ipsum"),
                Status.IN_PROGRESS,
                false, Owner.USER_1
        );

        // When
        final String serializedJson = objectMapper.writeValueAsString(givenTodo);

        // Then
        LOGGER.info(serializedJson);
        JSONAssert.assertEquals(TODO, serializedJson, JSONCompareMode.STRICT);
    }

    @Test
    void shouldDeserializeTodo() throws JacksonException {
        // Given

        // When
        final TodoAggregateRoot todo = objectMapper.readValue(TODO, TodoAggregateRoot.class);

        // Then
        assertThat(todo).isEqualTo(
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_1,
                        new Description("lorem ipsum"),
                        Status.IN_PROGRESS,
                        false, Owner.USER_1));
    }
}
