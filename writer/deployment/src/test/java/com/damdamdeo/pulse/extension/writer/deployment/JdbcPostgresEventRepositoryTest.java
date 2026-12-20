package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.connecteduser.UsernameEncoded;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.event.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.TestUsernameEncoder;
import com.damdamdeo.pulse.extension.core.executedby.UnableToEncodeException;
import com.damdamdeo.pulse.extension.core.executedby.UsernameEncoder;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import com.damdamdeo.pulse.extension.writer.runtime.InstantProvider;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Inject;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.postgresql.util.PSQLException;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JdbcPostgresEventRepositoryTest {

    private static ExecutedBy BOB = new ExecutedBy.EndUser(new Username("bob@mail.com"));

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class,
                    AbstractWriterTest.InMemoryTodoRepository.class))
            .withConfigurationResource("application.properties");

    @Inject
    EventRepository<TodoAggregateRoot, TodoCheckable, TodoId> todoEventRepository;

    @Inject
    DataSource dataSource;

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubUsernameEncoder implements UsernameEncoder {

        @Override
        public UsernameEncoded encode(final Username username, final OwnedBy ownedBy) throws UnableToEncodeException {
            return TestUsernameEncoder.INSTANCE.encode(username, ownedBy);
        }
    }

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubInstantProvider implements InstantProvider {

        @Override
        public Instant now() {
            return Instant.parse("2025-10-13T18:00:00Z");
        }
    }

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseProvider implements PassphraseProvider {

        @Override
        public Passphrase provide(final OwnedBy ownedBy) {
            return PassphraseSample.PASSPHRASE_1;
        }

        @Override
        public Passphrase ban(final OwnedBy ownedBy) throws UnableToBanPassphraseException {
            throw new IllegalStateException("Should not be called");
        }
    }

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseRepository implements PassphraseRepository {

        @Override
        public Optional<Passphrase> findBy(final OwnedBy ownedBy) {
            return Optional.of(PassphraseSample.PASSPHRASE_1);
        }

        @Override
        public Passphrase get(final OwnedBy ownedBy) throws UnableToRetrievePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public List<RetrievedPassphrase> list(List<OwnedBy> multiples) throws UnableToRetrievePassphraseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public Passphrase store(final OwnedBy ownedBy, final Passphrase passphrase) throws PassphraseAlreadyExistsException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public Passphrase update(final OwnedBy ownedBy, final Passphrase passphrase) throws UnableToStorePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }
    }

    @Test
    @Order(1)
    void shouldSave() {
        // Given
        final List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), BOB)));

        // When
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_1,
                        new Description("lorem ipsum"),
                        Status.IN_PROGRESS,
                        false, Owner.USER_1
                ), BOB);

        // Then
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement tEventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                                 SELECT aggregate_root_id, aggregate_root_type, version, stored_at, event_type, event_payload, owned_by, belongs_to, executed_by
                                 FROM event WHERE aggregate_root_id = ? AND aggregate_root_type = ?
                             """);
             final PreparedStatement tAggregateRootPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                                 SELECT aggregate_root_id, aggregate_root_type, last_version, aggregate_root_payload, owned_by, belongs_to
                                 FROM aggregate_root WHERE aggregate_root_id = ? AND aggregate_root_type = ?
                             """)) {
            tEventPreparedStatement.setString(1, TodoId.USER_1_TODO_1.id());
            tEventPreparedStatement.setString(2, "TodoAggregateRoot");
            tAggregateRootPreparedStatement.setString(1, TodoId.USER_1_TODO_1.id());
            tAggregateRootPreparedStatement.setString(2, "TodoAggregateRoot");
            try (final ResultSet tEventResultSet = tEventPreparedStatement.executeQuery();
                 final ResultSet tAggregateRootResultSet = tAggregateRootPreparedStatement.executeQuery()) {
                tEventResultSet.next();
                tAggregateRootResultSet.next();
                assertAll(
                        () -> assertThat(tEventResultSet.getString("aggregate_root_id")).isEqualTo(TodoId.USER_1_TODO_1.id()),
                        () -> assertThat(tEventResultSet.getString("aggregate_root_type")).isEqualTo("TodoAggregateRoot"),
                        () -> assertThat(tEventResultSet.getLong("version")).isEqualTo(0),
                        () -> assertThat(tEventResultSet.getString("stored_at")).isEqualTo("2025-10-13 20:00:00+02"),
                        () -> assertThat(tEventResultSet.getString("event_type")).isEqualTo("NewTodoCreated"),
                        () -> assertThat(tEventResultSet.getString("event_payload")).startsWith("\\x"),
                        () -> assertThat(tEventResultSet.getString("owned_by")).isEqualTo(TodoAggregateRoot.OWNED_BY_USER_1.id()),
                        () -> assertThat(tEventResultSet.getString("belongs_to")).isEqualTo(TodoAggregateRoot.BELONGS_TO_USER_1.id()),
                        () -> assertThat(tEventResultSet.getString("executed_by")).isEqualTo("EU:bobEncoded"),
                        () -> assertThat(tAggregateRootResultSet.getString("aggregate_root_id")).isEqualTo(
                                TodoId.USER_1_TODO_1.id()),
                        () -> assertThat(tAggregateRootResultSet.getString(
                                "aggregate_root_type")).isEqualTo("TodoAggregateRoot"),
                        () -> assertThat(tAggregateRootResultSet.getLong(
                                "last_version")).isEqualTo
                                (0),
                        () -> assertThat(tAggregateRootResultSet.getString("aggregate_root_payload")).startsWith("\\x"),
                        () -> assertThat(tAggregateRootResultSet.getString("owned_by")).isEqualTo(TodoAggregateRoot.OWNED_BY_USER_1.id()),
                        () -> assertThat(tAggregateRootResultSet.getString("belongs_to")).isEqualTo(TodoAggregateRoot.BELONGS_TO_USER_1.id()));
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @Order(2)
    void shouldUpsertAggregateRoot() {
        // Given
        todoEventRepository.save(List.of(
                        new VersionizedEvent<>(new AggregateVersion(0),
                                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), BOB))),
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_2,
                        new Description("lorem ipsum"),
                        Status.IN_PROGRESS,
                        false, Owner.USER_1
                ), BOB);

        // When
        todoEventRepository.save(List.of(
                        new VersionizedEvent<>(new AggregateVersion(1),
                                new ExecutedByEvent<>(new TodoMarkedAsDone(), BOB))),
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_2,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), BOB);

        // Then
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement tEventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                                 SELECT aggregate_root_id, aggregate_root_type, version, stored_at, event_type, event_payload, owned_by, belongs_to, executed_by
                                 FROM event WHERE aggregate_root_id = ? AND aggregate_root_type = ?
                             """);
             final PreparedStatement tAggregateRootPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                                 SELECT aggregate_root_id, aggregate_root_type, last_version, aggregate_root_payload, owned_by, belongs_to
                                 FROM aggregate_root WHERE aggregate_root_id = ? AND aggregate_root_type = ?
                             """)) {
            tEventPreparedStatement.setString(1, TodoId.USER_1_TODO_2.id());
            tEventPreparedStatement.setString(2, "TodoAggregateRoot");
            tAggregateRootPreparedStatement.setString(1, TodoId.USER_1_TODO_2.id());
            tAggregateRootPreparedStatement.setString(2, "TodoAggregateRoot");
            try (final ResultSet tEventResultSet = tEventPreparedStatement.executeQuery();
                 final ResultSet tAggregateRootResultSet = tAggregateRootPreparedStatement.executeQuery()) {
                tEventResultSet.next();
                assertAll(
                        () -> assertThat(tEventResultSet.getString("aggregate_root_id")).isEqualTo(TodoId.USER_1_TODO_2.id()),
                        () -> assertThat(tEventResultSet.getString("aggregate_root_type")).isEqualTo("TodoAggregateRoot"),
                        () -> assertThat(tEventResultSet.getLong("version")).isEqualTo(0),
                        () -> assertThat(tEventResultSet.getString("stored_at")).isEqualTo("2025-10-13 20:00:00+02"),
                        () -> assertThat(tEventResultSet.getString("event_type")).isEqualTo("NewTodoCreated"),
                        () -> assertThat(tEventResultSet.getString("event_payload")).startsWith("\\x"),
                        () -> assertThat(tEventResultSet.getString("owned_by")).isEqualTo(TodoAggregateRoot.OWNED_BY_USER_1.id()),
                        () -> assertThat(tEventResultSet.getString("belongs_to")).isEqualTo(TodoAggregateRoot.BELONGS_TO_USER_1.id()),
                        () -> assertThat(tEventResultSet.getString("executed_by")).isEqualTo("EU:bobEncoded"));
                tEventResultSet.next();
                assertAll(
                        () -> assertThat(tEventResultSet.getString("aggregate_root_id")).isEqualTo(TodoId.USER_1_TODO_2.id()),
                        () -> assertThat(tEventResultSet.getString("aggregate_root_type")).isEqualTo("TodoAggregateRoot"),
                        () -> assertThat(tEventResultSet.getLong("version")).isEqualTo(1),
                        () -> assertThat(tEventResultSet.getString("stored_at")).isEqualTo("2025-10-13 20:00:00+02"),
                        () -> assertThat(tEventResultSet.getString("event_type")).isEqualTo("TodoMarkedAsDone"),
                        () -> assertThat(tEventResultSet.getString("event_payload")).startsWith("\\x"),
                        () -> assertThat(tEventResultSet.getString("owned_by")).isEqualTo(TodoAggregateRoot.OWNED_BY_USER_1.id()),
                        () -> assertThat(tEventResultSet.getString("belongs_to")).isEqualTo(TodoAggregateRoot.BELONGS_TO_USER_1.id()),
                        () -> assertThat(tEventResultSet.getString("executed_by")).isEqualTo("EU:bobEncoded"));
                tAggregateRootResultSet.next();
                assertAll(
                        () -> assertThat(tAggregateRootResultSet.getString("aggregate_root_id")).isEqualTo(
                                TodoId.USER_1_TODO_2.id()),
                        () -> assertThat(tAggregateRootResultSet.getString(
                                "aggregate_root_type")).isEqualTo("TodoAggregateRoot"),
                        () -> assertThat(tAggregateRootResultSet.getLong(
                                "last_version")).isEqualTo
                                (1),
                        () -> assertThat(tAggregateRootResultSet.getString("aggregate_root_payload")).startsWith("\\x"),
                        () -> assertThat(tAggregateRootResultSet.getString(
                                "owned_by")).isEqualTo(TodoAggregateRoot.OWNED_BY_USER_1.id()),
                        () -> assertThat(tAggregateRootResultSet.getString(
                                "belongs_to")).isEqualTo(TodoAggregateRoot.BELONGS_TO_USER_1.id()));
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @Order(3)
    void shouldLoadOrderByVersionASC() {
        // Given
        List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_3,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), ExecutedBy.NotAvailable.INSTANCE);

        // When
        final List<ExecutedByEvent<TodoId>> events = todoEventRepository.loadOrderByVersionASC(TodoId.USER_1_TODO_3);

        // Then
        assertThat(events).containsExactly(
                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE),
                new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE));
    }

    @Test
    @Order(4)
    void shouldPartialLoadAggregate() {
        // Given
        List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_4,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), ExecutedBy.NotAvailable.INSTANCE);

        // When
        final List<ExecutedByEvent<TodoId>> events = todoEventRepository.loadOrderByVersionASC(
                TodoId.USER_1_TODO_4, new AggregateVersion(1));

        // Then
        assertThat(events).containsExactly(
                new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE),
                new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE));
    }

    @Test
    void shouldFailWhenEventIsAlreadyPresent() throws SQLException {
        // Given
        insertEvent("00000000-0000-0000-0000-000000000006", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        // When && Then
        assertThatThrownBy(() -> insertEvent("00000000-0000-0000-0000-000000000006", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB))
                .isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: Event already present while should not be ! aggregate_root_id 00000000-0000-0000-0000-000000000006 aggregate_root_type Todo");
    }

    @Test
    void shouldFailWhenNewVersionIsNotPreviousOnePlusOne() throws SQLException {
        // Given
        insertEvent("00000000-0000-0000-0000-000000000007", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        // When && Then
        assertThatThrownBy(() -> {
            insertEvent("00000000-0000-0000-0000-000000000007", "Todo", 2,
                    Instant.parse("2025-10-13T18:01:00Z"), "TodoMarkedAsDone", "\\x",
                    TodoAggregateRoot.OWNED_BY_USER_1, BOB);
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: current version unexpected 2 - expected version 1");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventAggregateType() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000008", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET event_payload = '{\"description\": \"lorem ipsum\"}'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000008'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventAggregateId() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000009", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET aggregate_root_id = '00000000-0000-0000-0000-000000000019'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000009'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventVersion() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000010", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET version = 1 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000010'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventStoredAt() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000011", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET stored_at = ?
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000011'
                                 """)) {
                ps.setTimestamp(1, Timestamp.from(Instant.now()));
                try (final ResultSet rs = ps.executeQuery()) {
                }
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventType() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000012", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET event_type = 'boom'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000012'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventPayload() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000013", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET event_payload = '{\"description\": \"lorem ipsum\"}'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000013'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventBelongsTo() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000014", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET belongs_to = 'Damien'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000014'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventOwnedBy() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000015", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET owned_by = 'Alban'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000015'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToUpdateAnEventExecutedBy() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000016", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 UPDATE event SET executed_by = 'EU:alice'
                                 WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000016'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldPreventMutabilityByFailingToDeleteAnEvent() throws SQLException {
        insertEvent("00000000-0000-0000-0000-000000000017", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 DELETE FROM event WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000017'
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldStoreExecutedByAnonymous() throws SQLException {
        // Given

        // When
        insertEvent("00000000-0000-0000-0000-000000000018", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, ExecutedBy.Anonymous.INSTANCE);

        // Then
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement tEventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT executed_by FROM event WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000018'
                             """)) {
            try (final ResultSet tEventResultSet = tEventPreparedStatement.executeQuery()) {
                tEventResultSet.next();
                assertThat(tEventResultSet.getString("executed_by")).isEqualTo("A");
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldStoreExecutedByEndUser() throws SQLException {
        // Given

        // When
        insertEvent("00000000-0000-0000-0000-000000000019", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, BOB);

        // Then
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement tEventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT executed_by FROM event WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000019'
                             """)) {
            try (final ResultSet tEventResultSet = tEventPreparedStatement.executeQuery()) {
                tEventResultSet.next();
                assertThat(tEventResultSet.getString("executed_by")).isEqualTo("EU:bobEncoded");
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldStoreExecutedByServiceAccount() throws SQLException {
        // Given

        // When
        insertEvent("00000000-0000-0000-0000-000000000020", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, new ExecutedBy.ServiceAccount("service-account-quarkus-app"));

        // Then
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement tEventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT executed_by FROM event WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000020'
                             """)) {
            try (final ResultSet tEventResultSet = tEventPreparedStatement.executeQuery()) {
                tEventResultSet.next();
                assertThat(tEventResultSet.getString("executed_by")).isEqualTo("SA:service-account-quarkus-app");
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldStoreExecutedByNotAvailable() throws SQLException {
        // Given

        // When
        insertEvent("00000000-0000-0000-0000-000000000021", "Todo", 0,
                Instant.parse("2025-10-13T18:00:00Z"), "NewTodoCreated", "\\x",
                TodoAggregateRoot.OWNED_BY_USER_1, ExecutedBy.NotAvailable.INSTANCE);

        // Then
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement tEventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT executed_by FROM event WHERE aggregate_root_id = '00000000-0000-0000-0000-000000000021'
                             """)) {
            try (final ResultSet tEventResultSet = tEventPreparedStatement.executeQuery()) {
                tEventResultSet.next();
                assertThat(tEventResultSet.getString("executed_by")).isEqualTo("NA");
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldPreventMutabilityByFailingToTruncateEventStoreTable() {
        assertThatThrownBy(() -> {
            try (final Connection connection = dataSource.getConnection();
                 final PreparedStatement ps = connection.prepareStatement(
                         // language=sql
                         """
                                 TRUNCATE TABLE event
                                 """);
                 final ResultSet rs = ps.executeQuery()) {
            }
        }).isExactlyInstanceOf(PSQLException.class)
                .hasMessageContaining("ERROR: not allowed");
    }

    @Test
    void shouldFindLastVersionById() {
        // Given
        List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_5,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), ExecutedBy.NotAvailable.INSTANCE);

        // When
        final Optional<AggregateVersion> version = todoEventRepository.findLastAggregateVersionById(TodoId.USER_1_TODO_5);

        // Then
        assertThat(version).hasValue(new AggregateVersion(1));
    }

    @Test
    void shouldFindEventMetadataByIdOrderByVersionASC() throws SQLException {
        // Given
        List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_6,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), ExecutedBy.NotAvailable.INSTANCE);

        // When
        final List<EventMetadata> eventMetadataByIdOrderByVersionASC = todoEventRepository.findEventMetadataByIdOrderByVersionASC(
                TodoId.USER_1_TODO_6);

        // Then
        assertThat(eventMetadataByIdOrderByVersionASC).containsExactly(
                new EventMetadata(
                        new AggregateRootType("TodoAggregateRoot"), new EventType("NewTodoCreated"), new AggregateVersion(0),
                        new StoredAt(LocalDateTime.of(2025, Month.OCTOBER, 13, 18, 0, 0).toInstant(ZoneOffset.UTC)),
                        TodoAggregateRoot.OWNED_BY_USER_1, TodoAggregateRoot.BELONGS_TO_USER_1, ExecutedBy.NotAvailable.INSTANCE),
                new EventMetadata(
                        new AggregateRootType("TodoAggregateRoot"), new EventType("TodoMarkedAsDone"), new AggregateVersion(1),
                        new StoredAt(LocalDateTime.of(2025, Month.OCTOBER, 13, 18, 0, 0).toInstant(ZoneOffset.UTC)),
                        TodoAggregateRoot.OWNED_BY_USER_1, TodoAggregateRoot.BELONGS_TO_USER_1, ExecutedBy.NotAvailable.INSTANCE));
    }

    @Test
    void shouldFindEventMetadataByIdAndEventsOrderByVersionASC() {
        // Given
        List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_7,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), ExecutedBy.NotAvailable.INSTANCE);

        // When
        final List<EventMetadata> eventMetadataByIdOrderByVersionASC = todoEventRepository.findEventMetadataByIdAndEventsOrderByVersionASC(
                TodoId.USER_1_TODO_7, List.of(TodoMarkedAsDone.class));

        // Then
        assertThat(eventMetadataByIdOrderByVersionASC).containsExactly(new EventMetadata(
                new AggregateRootType("TodoAggregateRoot"), new EventType("TodoMarkedAsDone"), new AggregateVersion(1),
                new StoredAt(LocalDateTime.of(2025, Month.OCTOBER, 13, 18, 0, 0).toInstant(ZoneOffset.UTC)),
                TodoAggregateRoot.OWNED_BY_USER_1, TodoAggregateRoot.BELONGS_TO_USER_1, ExecutedBy.NotAvailable.INSTANCE));
    }

    @Test
    void shouldReturnFalseWhenNoEventIsPresent() {
        // Given

        // When
        final boolean hasEventsFor = todoEventRepository.hasEventsFor(TodoId.USER_1_TODO_8);

        // Then
        assertThat(hasEventsFor).isFalse();
    }

    @Test
    void shouldReturnTrueWhenAtLeastOneEventIsPresent() {
        // Given
        List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_9,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), ExecutedBy.NotAvailable.INSTANCE);

        // When
        final boolean hasEventsFor = todoEventRepository.hasEventsFor(TodoId.USER_1_TODO_9);

        // Then
        assertThat(hasEventsFor).isTrue();
    }

    private void insertEvent(final String aggregateRootId, final String aggregateRootType, final Integer version,
                             final Instant storedAt, final String eventType, final String encryptedEventPayload,
                             final OwnedBy ownedBy, final ExecutedBy executedBy) throws SQLException {
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement preparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             INSERT INTO event (aggregate_root_id, aggregate_root_type, version, stored_at, event_type, event_payload, owned_by, belongs_to, executed_by) 
                             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                             """)) {
            preparedStatement.setString(1, aggregateRootId);
            preparedStatement.setString(2, aggregateRootType);
            preparedStatement.setLong(3, version);
            preparedStatement.setTimestamp(4, Timestamp.from(storedAt));
            preparedStatement.setString(5, eventType);
            preparedStatement.setBytes(6, encryptedEventPayload.getBytes(StandardCharsets.UTF_8));
            preparedStatement.setString(7, ownedBy.id());
            preparedStatement.setString(8, aggregateRootId);
            preparedStatement.setString(9, executedBy.encode(TestUsernameEncoder.INSTANCE, ownedBy).encoded());
            preparedStatement.executeUpdate();
        } catch (final UnableToEncodeException e) {
            throw new RuntimeException(e);
        }
    }
}
