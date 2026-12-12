package com.damdamdeo.pulse.extension.query.runtime.serialization;

import com.damdamdeo.pulse.extension.common.runtime.serialization.CommonObjectMapperCustomizer;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectionIdSerializationTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        final JsonMapper.Builder builder = JsonMapper.builder();
        new CommonObjectMapperCustomizer(List.of()).customize(builder);
        new ProjectionIdObjectMapperCustomizer().customize(builder);
        objectMapper = builder.build();
    }

    @Test
    void shouldRoundTripRootProjectionIdUsingItsGenericType() throws Exception {
        final ProjectionId<UserId> projectionId = ProjectionId.from(UserId.USER_1);

        final String json = objectMapper.writeValueAsString(projectionId);
        final ProjectionId<UserId> restored = objectMapper.readValue(json, new TypeReference<>() {
        });

        assertAll(
                () -> assertEquals(projectionId, restored),
                () -> assertEquals(UserId.USER_1.id(), objectMapper.readTree(json).get("id").stringValue()));
    }

    @Test
    void shouldPreserveProjectionIdDistinctFromLinkedAggregateId() throws Exception {
        final String id = UserId.USER_1.id() + "-projection";
        final ProjectionId<UserId> projectionId = ProjectionId.from(() -> id, UserId.USER_1);

        final String json = objectMapper.writeValueAsString(projectionId);
        final ProjectionId<UserId> restored = objectMapper.readValue(json, new TypeReference<>() {
        });

        assertAll(
                () -> assertEquals(id, restored.id().id()),
                () -> assertEquals(UserId.USER_1, restored.linkTo()));
    }

    @Test
    void shouldRejectProjectionIdWithoutConcreteGenericType() {
        assertThrows(JacksonException.class,
                () -> objectMapper.readValue("{}", ProjectionId.class));
    }
}
