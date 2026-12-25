package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.query.TodoEntity;
import com.damdamdeo.pulse.extension.core.query.TodoRepository;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractWriterTest {

    @ApplicationScoped
    @Unremovable
    public static class InMemoryTodoRepository implements TodoRepository {

        private final Map<TodoId, TodoEntity> todos = new ConcurrentHashMap<>();

        @Override
        public void store(final TodoEntity entity) {
            todos.put(entity.todoId(), entity);
        }

        @Override
        public TodoEntity getByTodoId(final TodoId todoId) {
            return todos.get(todoId);
        }

        @Override
        public Collection<TodoEntity> findAll() {
            return List.copyOf(todos.values());
        }
    }

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseRepository implements PassphraseRepository {

        private Map<OwnedBy, Passphrase> passphrases = new HashMap<>();

        @Override
        public Optional<Passphrase> findBy(final OwnedBy ownedBy) {
            return Optional.ofNullable(passphrases.get(ownedBy));
        }

        @Override
        public Passphrase get(OwnedBy ownedBy) throws UnableToRetrievePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public List<RetrievedPassphrase> list(List<OwnedBy> multiples) throws UnableToRetrievePassphraseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public Passphrase store(final OwnedBy ownedBy, final Passphrase passphrase) throws PassphraseAlreadyExistsException {
            passphrases.put(ownedBy, passphrase);
            return passphrase;
        }

        @Override
        public Passphrase update(OwnedBy ownedBy, Passphrase passphrase) throws UnableToStorePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }
    }

    protected List<String> listEventsAggregateRootId(final DataSource dataSource) {
        Objects.requireNonNull(dataSource);
        final List<String> aggregateRootIds = new ArrayList<>();
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT aggregate_root_id FROM event
                             """);
             final ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                aggregateRootIds.add(rs.getString("aggregate_root_id"));
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
        return aggregateRootIds;
    }

    protected List<String> listEventsAggregateRootIdAggregateRootTypeEventType(final DataSource dataSource) {
        Objects.requireNonNull(dataSource);
        final List<String> aggregateRootIds = new ArrayList<>();
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT aggregate_root_id, aggregate_root_type, event_type FROM event
                             """);
             final ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                aggregateRootIds.add(rs.getString("aggregate_root_id") + "|" + rs.getString("aggregate_root_type")
                        + "|" + rs.getString("event_type"));
            }
        } catch (final SQLException exception) {
            throw new RuntimeException(exception);
        }
        return aggregateRootIds;
    }
}
