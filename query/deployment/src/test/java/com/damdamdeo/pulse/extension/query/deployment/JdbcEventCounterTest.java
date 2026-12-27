package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.event.NewTodoCreated;
import com.damdamdeo.pulse.extension.core.event.TodoItemAdded;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.query.TodoChecklistEntity;
import com.damdamdeo.pulse.extension.query.runtime.EventCounterException;
import com.damdamdeo.pulse.extension.query.runtime.JdbcEventCounter;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class JdbcEventCounterTest {

    // TODO should mutualise
    private static ExecutedBy BOB = new ExecutedBy.ServiceAccount("bob");
    private static ExecutedBy ALICE = new ExecutedBy.ServiceAccount("alice");

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(StubPassphraseProvider.class,
                    TodoView.class, TodoChecklistEntity.class, EventTestRepository.class))
            .withConfigurationResource("application.properties");

    @Inject
    EventTestRepository eventTestRepository;

    @Inject
    JdbcEventCounter jdbcEventCounter;

    @Inject
    DataSource dataSource;

    @Test
    void shouldTriggerUpdateCounters() throws EventCounterException {
        // Given
        {
            final TodoAggregateRoot todo = new TodoAggregateRoot(
                    TodoId.USER_1_TODO_1,
                    new Description("IMPORTANT: pulse extension development"),
                    Status.IN_PROGRESS,
                    true, Owner.USER_1);
            eventTestRepository.insert(
                    new NewTodoCreated("IMPORTANT: pulse extension development", Owner.USER_1),
                    todo,
                    todo.ownedBy(),
                    BOB);
        }
        {
            final TodoChecklistAggregateRoot todoChecklist = new TodoChecklistAggregateRoot(
                    TodoChecklistId.USER_1_TODO_1_1,
                    new Description("Implement Projection feature"));
            eventTestRepository.insert(
                    new TodoItemAdded(new Description("Implement Projection feature")),
                    todoChecklist,
                    todoChecklist.ownedBy(),
                    ALICE);
        }
        {
            final TodoAggregateRoot todo = new TodoAggregateRoot(
                    TodoId.USER_1_TODO_2,
                    new Description("Organization vacancies"),
                    Status.IN_PROGRESS,
                    false, Owner.USER_1);
            eventTestRepository.insert(
                    new NewTodoCreated("Organization vacancies", Owner.USER_1),
                    todo,
                    todo.ownedBy(),
                    BOB);
        }
        {
            final TodoChecklistAggregateRoot todoChecklist = new TodoChecklistAggregateRoot(
                    TodoChecklistId.USER_1_TODO_2_1,
                    new Description("Go see family"));
            eventTestRepository.insert(
                    new TodoItemAdded(new Description("Go see family")),
                    todoChecklist,
                    todoChecklist.ownedBy(),
                    BOB);
        }
        final TodoAggregateRoot todo = new TodoAggregateRoot(
                TodoId.USER_2_TODO_1,
                new Description("Bob vacancies"),
                Status.IN_PROGRESS,
                false, Owner.USER_1);
        eventTestRepository.insert(
                new NewTodoCreated("Bob vacancies", Owner.USER_1),
                todo,
                todo.ownedBy(),
                BOB);

        // When
        final Integer byAggregateId = jdbcEventCounter.byAggregateId(TodoId.USER_1_TODO_2);
        final Integer byOwnedBy = jdbcEventCounter.byOwnedBy(todo.ownedBy());

        final List<String> counts = new ArrayList<>();
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement("SELECT counter_type, counter_id, event_count FROM event_counter");
             final ResultSet resultSet = ps.executeQuery()) {
            while (resultSet.next()) {
                counts.add(resultSet.getString("counter_type") + "|" + resultSet.getString("counter_id") + "|" + resultSet.getInt("event_count"));
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }

        assertAll(
                () -> assertThat(byAggregateId).isEqualTo(1),
                () -> assertThat(byOwnedBy).isEqualTo(1),
                () -> assertThat(counts).containsExactly("AGGREGATE_ID|U000001-T000001|1",
                        "AGGREGATE_ID|U000001-T000001-CL000001|1",
                        "AGGREGATE_ID|U000001-T000002|1",
                        "AGGREGATE_ID|U000001-T000002-CL000001|1",
                        "OWNED_BY|U000001|4",
                        "AGGREGATE_ID|U000002-T000001|1",
                        "OWNED_BY|U000002|1")
        );
    }
}
