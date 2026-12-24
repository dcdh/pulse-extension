package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.CreateTodo;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.event.ExecutedByEvent;
import com.damdamdeo.pulse.extension.core.event.NewTodoCreated;
import com.damdamdeo.pulse.extension.core.event.VersionizedEvent;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.writer.deployment.writeusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.writeusecase.StubExecutedByResolver;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

public class CommandHandlerTest extends AbstractWriterTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardWriteUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class))
            .withConfigurationResource("application.properties");

    @Inject
    CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> commandHandler;

    @Inject
    DataSource dataSource;

    @Inject
    ExecutionContextProvider executionContextProvider;

    @Test
    void shouldExecuteCommand() throws CommandException {
        // Given
        final CreateTodo givenCreateTodo = new CreateTodo(new Description("lorem ipsum"), Owner.USER_1);

        // When
        final Handled<TodoAggregateRoot, TodoCheckable, TodoId> todoCreated = commandHandler.handle(sequenceNumber -> new TodoId(UserId.USER_1, sequenceNumber), givenCreateTodo,
                DuplicateTodoException::new);

        // Then
        assertAll(
                () -> assertThat(todoCreated.id()).isEqualTo(TodoId.USER_1_TODO_1),
                () -> assertThat(todoCreated.aggregateRoot().description().description()).isEqualTo("lorem ipsum"),
                () -> assertThat(todoCreated.aggregateRoot().status()).isEqualTo(Status.IN_PROGRESS),
                () -> assertThat(todoCreated.aggregateRoot().important()).isEqualTo(Boolean.FALSE),
                () -> assertThat(todoCreated.aggregateRoot().availableActions(executionContextProvider.provide())).containsExactly("markTodoAsDone"),
                () -> assertThat(todoCreated.events()).containsExactly(
                        new VersionizedEvent<>(new AggregateVersion(0),
                                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)))
        );

        final int count = countEventsInEventStore();
        assertThat(count).isEqualTo(1);
    }

    private int countEventsInEventStore() {
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT COUNT(*) AS count FROM event
                             """);
             final ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("count");
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static final class DuplicateTodoException extends DuplicateAggregateException {

        private final TodoId todoId;

        public DuplicateTodoException(final TodoId todoId) {
            this.todoId = Objects.requireNonNull(todoId);
        }
    }
}
