package com.damdamdeo.pulse.extension.writer.runtime.serializer;

import com.damdamdeo.pulse.extension.common.runtime.serialization.DomainObjectMapperProducer;
import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.event.Event;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.json.JsonException;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class SerializerTest {

    static class TodoMixin {

        @JsonCreator
        public TodoMixin(
                @JsonProperty("id") TodoId var1,
                @JsonProperty("description") Description var2,
                @JsonProperty("status") Status var3,
                @JsonProperty("important") boolean var4,
                @JsonProperty("owner") Owner var5
        ) {
        }
    }

    static class TodoIdMixin {

        @JsonCreator
        public TodoIdMixin(
                @JsonProperty("user") String var1,
                @JsonProperty("sequence") Long var2
        ) {
        }
    }

    static class TodoChecklistMixin {

        @JsonCreator
        public TodoChecklistMixin(
                @JsonProperty("id") TodoChecklistId var1,
                @JsonProperty("description") Description var2
        ) {
        }
    }

    static class TodoChecklistIdMixin {

        @JsonCreator
        public TodoChecklistIdMixin(
                @JsonProperty("todoId") TodoId var1,
                @JsonProperty("index") Long var2
        ) {
        }
    }

    static class OwnerMixin {

        @JsonCreator
        public OwnerMixin(
                @JsonProperty("user") String var1
        ) {
        }
    }

    record TodoChecklist(TodoChecklistId todoChecklistId, Description description) {

    }

    static final class FullTodo extends AggregateRoot<TodoId, TodoCheckable> {

        private String description;
        private Status status;
        private boolean important = false;
        private List<TodoChecklist> todoChecklist = new ArrayList<>();

        public FullTodo(final TodoId id) {
            super(id);
        }

        @Override
        public Behavior<TodoId, TodoCheckable> behavior(final Behavior.BehaviorBuilder<TodoId, TodoCheckable> behaviorBuilder) {
            throw new IllegalStateException("Should not be called");
        }

        public FullTodo(final TodoId id,
                        final String description,
                        final Status status,
                        final boolean important,
                        final List<TodoChecklist> todoChecklist) {
            super(id);
            this.description = description;
            this.status = status;
            this.important = important;
            this.todoChecklist = todoChecklist;
        }

        @Override
        public BelongsTo belongsTo() {
            return BelongsTo.himself(this);
        }

        @Override
        public OwnedBy ownedBy() {
            return OwnedBy.himself(this);
        }
    }

    static class FullTodoMixin {

        @JsonCreator
        public FullTodoMixin(
                @JsonProperty("id") TodoId var1,
                @JsonProperty("description") String var2,
                @JsonProperty("status") Status var3,
                @JsonProperty("important") boolean var4,
                @JsonProperty("todoChecklist") List<TodoChecklist> var5
        ) {
        }
    }

    public record NombreDeConvives(Integer nombre) {

        public NombreDeConvives {
            Objects.requireNonNull(nombre);
        }
    }

    public record CommandeEnCoursDePrise(NombreDeConvives nombreDeConvives) implements Event<TodoId> {

        public CommandeEnCoursDePrise {
            Objects.requireNonNull(nombreDeConvives);
        }
    }

    static class NombreDeConvivesMixIn {
        @JsonCreator
        public NombreDeConvivesMixIn(@JsonProperty("nombre") Integer var1) {

        }
    }

    static class CommandeEnCoursDePriseMixIn {
        @JsonCreator
        public CommandeEnCoursDePriseMixIn(@JsonProperty("nombreDeConvives") NombreDeConvives var1) {

        }
    }

    static final JsonMapper.Builder OBJECT_MAPPER = JsonMapper.builder();

    static {
        OBJECT_MAPPER.addMixIn(TodoAggregateRoot.class, TodoMixin.class);
        OBJECT_MAPPER.addMixIn(TodoId.class, TodoIdMixin.class);
        OBJECT_MAPPER.addMixIn(TodoChecklist.class, TodoChecklistMixin.class);
        OBJECT_MAPPER.addMixIn(TodoChecklistId.class, TodoChecklistIdMixin.class);
        OBJECT_MAPPER.addMixIn(Owner.class, OwnerMixin.class);
        OBJECT_MAPPER.addMixIn(FullTodo.class, FullTodoMixin.class);
        OBJECT_MAPPER.addMixIn(NombreDeConvives.class, NombreDeConvivesMixIn.class);
        OBJECT_MAPPER.addMixIn(CommandeEnCoursDePrise.class, CommandeEnCoursDePriseMixIn.class);
        DomainObjectMapperProducer.customizeObjectMapper(OBJECT_MAPPER, List.of());
    }

    private static final String TODO =
            // language=json
            """
                    {
                       "id": {
                         "userId": {
                           "sequence": "000001"
                         },
                         "sequence": "000001"
                       },
                       "description": {"description": "lorem ipsum"},
                       "status": "DONE",
                       "important": false,
                       "owner": {
                         "id": {
                           "sequence": "000001"
                         }
                       },
                       "nullableField": null,
                       "ownedBy" : "U000001",
                       "belongsTo" : "U000001"
                    }
                    """;

    private static final String FULL_TODO =
            // language=json
            """
                    {
                      "id": {
                        "userId": {
                          "sequence": "000001"
                        },
                        "sequence": "000001"
                      },
                      "description": "lorem ipsum",
                      "status": "DONE",
                      "important": false,
                      "todoChecklistList": [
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
                          "description": {
                            "description": "Implement Projection feature"
                          },
                          "belongsTo": "U000001-T000001",
                          "ownedBy": "U000001"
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
                          "description": {
                            "description": "Organization vacancies"
                          },
                          "belongsTo": "U000001-T000001",
                          "ownedBy": "U000001"
                        }
                      ],
                      "belongsTo": "U000001-T000001",
                      "ownedBy": "U000001-T000001"
                    }
                    """;

    @Test
    void shouldSerializeTodo() throws JsonException, JSONException {
        // Given
        final TodoAggregateRoot given = new TodoAggregateRoot(TodoId.USER_1_TODO_1,
                new Description("lorem ipsum"),
                Status.DONE,
                false,
                Owner.USER_1);

        // When
        final String serialized = OBJECT_MAPPER.build().writeValueAsString(given);

        // Then
        System.out.println(serialized);
        JSONAssert.assertEquals(TODO, serialized, JSONCompareMode.STRICT);
    }

    @Test
    void shouldDeserializedTodo() throws JsonException {
        // Given

        // When
        final TodoAggregateRoot deserializedTodo = OBJECT_MAPPER.build().readValue(TODO, TodoAggregateRoot.class);

        // Then
        assertThat(deserializedTodo).isEqualTo(new TodoAggregateRoot(
                TodoId.USER_1_TODO_1,
                new Description("lorem ipsum"),
                Status.DONE,
                false,
                Owner.USER_1
        ));
    }

    @Test
    void shouldSerializeFullTodo() throws JsonException, JSONException {
        // Given
        final FullTodo given = new FullTodo(
                TodoId.USER_1_TODO_1,
                "lorem ipsum",
                Status.DONE,
                false,
                List.of(
                        new TodoChecklist(
                                TodoChecklistId.USER_1_TODO_1_1, new Description("Implement Projection feature")),
                        new TodoChecklist(
                                TodoChecklistId.USER_1_TODO_1_2, new Description("Organization vacancies")
                        )
                ));

        // When
        final String serialized = OBJECT_MAPPER.build().writeValueAsString(given);

        // Then
        JSONAssert.assertEquals(FULL_TODO, serialized, JSONCompareMode.STRICT);
    }

    @Test
    void shouldDeserializedFullTodo() throws JsonException {
        // Given

        // When
        final FullTodo deserializedFullTodo = OBJECT_MAPPER.build().readValue(FULL_TODO, FullTodo.class);

        // Then
        assertThat(deserializedFullTodo).isEqualTo(new FullTodo(
                TodoId.USER_1_TODO_1,
                "lorem ipsum",
                Status.DONE,
                false,
                List.of(
                        new TodoChecklist(
                                TodoChecklistId.USER_1_TODO_1_1, new Description("Implement Projection feature")),
                        new TodoChecklist(
                                TodoChecklistId.USER_1_TODO_1_2, new Description("Organization vacancies")
                        )
                )
        ));
    }

    @Test
    void should() throws JsonException {
        // System.out.println(OBJECT_MAPPER.writeValueAsString(new CommandeEnCoursDePrise(new NombreDeConvives(10))));
        CommandeEnCoursDePrise commandeEnCoursDePrise = OBJECT_MAPPER.build().readValue(
                // language=json
                """
                        {
                          "nombreDeConvives": {
                            "nombre":10
                          }
                        }
                        """, CommandeEnCoursDePrise.class);
        assertThat(commandeEnCoursDePrise).isEqualTo(new CommandeEnCoursDePrise(new NombreDeConvives(10)));
    }
}
