package com.damdamdeo.pulse.extension.writer.runtime;

import com.damdamdeo.pulse.extension.common.runtime.serialization.Domain;
import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.event.*;
import com.damdamdeo.pulse.extension.core.executedby.*;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import org.apache.commons.lang3.Validate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

public abstract class JdbcPostgresEventRepository<A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> implements EventRepository<A, T, K> {

    final Logger LOGGER = Logger.getLogger(this.getClass().getName());

    @Inject
    Provider<DataSource> dataSource;

    @Inject
    InstantProvider instantProvider;

    @Inject
    @Domain
    ObjectMapper objectMapper;

    @Inject
    PassphraseProvider passphraseProvider;

    @Inject
    DecryptionService decryptionService;

    @Inject
    EventClazzDiscovery eventClazzDiscovery;

    @Inject
    UsernameEncoder usernameEncoder;

    @Inject
    UsernameDecoder usernameDecoder;

    @Override
    public void save(final List<VersionizedEvent<K>> versionizedEvents, final AggregateRoot<K, T> aggregateRoot, final ExecutedBy executedBy)
            throws EventStoreException {
        Objects.requireNonNull(versionizedEvents);
        Objects.requireNonNull(aggregateRoot);
        Objects.requireNonNull(executedBy);
        Validate.validState(!executedBy.value().equals(ExecutedBy.Banned.DISCRIMINANT));
        if (versionizedEvents.isEmpty()) {
            return;
        }
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement eventPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             INSERT INTO event (aggregate_root_id, aggregate_root_type, version, stored_at, event_type, event_payload, owned_by, belongs_to, executed_by) 
                             VALUES (?, ?, ?, ?, ?, public.pgp_sym_encrypt(?::text, ?), ?, ?, ?)
                             """);
             final PreparedStatement aggregatePreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             INSERT INTO aggregate_root (aggregate_root_id, aggregate_root_type, last_version, aggregate_root_payload, owned_by, belongs_to)
                             VALUES (?,?,?, public.pgp_sym_encrypt(?::text, ?), ?, ?)
                             ON CONFLICT (aggregate_root_id, aggregate_root_type)
                             DO UPDATE
                             SET
                                 last_version = EXCLUDED.last_version,
                                 aggregate_root_payload = EXCLUDED.aggregate_root_payload;
                             """)) {
            connection.setAutoCommit(false);
            final K aggregateId = aggregateRoot.id();
            final OwnedBy ownedBy = aggregateRoot.ownedBy();
            AggregateVersion lastVersion = null;
            for (final VersionizedEvent<K> versionizedEvent : versionizedEvents) {
                final String eventPayload = objectMapper.writeValueAsString(versionizedEvent.event());
                LOGGER.fine(eventPayload);
                eventPreparedStatement.setString(1, aggregateId.id());
                eventPreparedStatement.setString(2, getAggregateClass().getSimpleName());
                eventPreparedStatement.setLong(3, versionizedEvent.version().version());
                eventPreparedStatement.setTimestamp(4, Timestamp.from(instantProvider.now()));
                eventPreparedStatement.setString(5, versionizedEvent.event().getClass().getSimpleName());
                eventPreparedStatement.setString(6, eventPayload);
                eventPreparedStatement.setString(7, new String(passphraseProvider.provide(ownedBy).passphrase()));
                eventPreparedStatement.setString(8, ownedBy.id());
                eventPreparedStatement.setString(9, aggregateRoot.belongsTo().id());
                eventPreparedStatement.setString(10, executedBy.encode(usernameEncoder, ownedBy).encoded());
                eventPreparedStatement.addBatch();
                lastVersion = versionizedEvent.version();
            }
            eventPreparedStatement.executeBatch();
            final String aggregateRootPayload = objectMapper.writeValueAsString(aggregateRoot);
            LOGGER.fine(aggregateRootPayload);
            aggregatePreparedStatement.setString(1, aggregateId.id());
            aggregatePreparedStatement.setString(2, getAggregateClass().getSimpleName());
            aggregatePreparedStatement.setLong(3, lastVersion.version());
            aggregatePreparedStatement.setString(4, aggregateRootPayload);
            aggregatePreparedStatement.setString(5, new String(passphraseProvider.provide(ownedBy).passphrase()));
            aggregatePreparedStatement.setString(6, ownedBy.id());
            aggregatePreparedStatement.setString(7, aggregateRoot.belongsTo().id());
            aggregatePreparedStatement.executeUpdate();
        } catch (final JacksonException | SQLException | UnableToProvidePassphraseException |
                       UnableToEncodeException exception) {
            throw new EventStoreException(exception);
        }
    }

    @Override
    public List<ExecutedByEvent<K>> loadOrderByVersionASC(K id) throws EventStoreException {
        Objects.requireNonNull(id);
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement nbOfEventsStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT COUNT(*) AS nb_of_events FROM event e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ?
                             """);
             final PreparedStatement loadStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT e.event_payload AS event_payload, e.event_type AS event_type, e.owned_by AS owned_by, e.executed_by as executed_by FROM event e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ? ORDER BY e.version ASC
                             """)) {
            connection.setAutoCommit(false);
            nbOfEventsStmt.setString(1, id.id());
            nbOfEventsStmt.setString(2, getAggregateClass().getSimpleName());
            try (final ResultSet nbOfEventsResultSet = nbOfEventsStmt.executeQuery()) {
                nbOfEventsResultSet.next();
                final int nbOfEvents = nbOfEventsResultSet.getInt("nb_of_events");
                loadStmt.setString(1, id.id());
                loadStmt.setString(2, getAggregateClass().getSimpleName());
                final List<ExecutedByEvent<K>> events = new ArrayList<>(nbOfEvents);
                try (final ResultSet resultSet = loadStmt.executeQuery()) {
                    while (resultSet.next()) {
                        final OwnedBy ownedBy = new OwnedBy(resultSet.getString("owned_by"));
                        final ExecutedBy executedBy = new ExecutedByEncoded(resultSet.getString("executed_by"), ownedBy)
                                .to(usernameDecoder);
                        final Decrypted<byte[]> decryptedEventPayload = decryptionService.decrypt(Encrypted.of(resultSet.getBytes("event_payload")), ownedBy);
                        LOGGER.fine(new String(decryptedEventPayload.payload()));
                        final Event<K> event = (Event<K>)
                                objectMapper.readValue(decryptedEventPayload.payload(),
                                        eventClazzDiscovery.from(resultSet.getString("event_type")));
                        events.add(new ExecutedByEvent<>(event, executedBy));
                    }
                } catch (final ClassNotFoundException | JacksonException | DecryptionException exception) {
                    throw new EventStoreException(exception);
                }
                return events;
            }
        } catch (final SQLException exception) {
            throw new EventStoreException(exception);
        }
    }

    @Override
    public List<ExecutedByEvent<K>> loadOrderByVersionASC(final K id, final AggregateVersion aggregateVersionRequested) throws EventStoreException {
        Objects.requireNonNull(id);
        Objects.requireNonNull(aggregateVersionRequested);
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement loadStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT e.event_payload AS event_payload, e.event_type AS event_type, e.owned_by AS owned_by, e.executed_by as executed_by FROM event e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ? AND e.version <= ? ORDER BY e.version ASC
                             """)) {
            connection.setAutoCommit(false);
            loadStmt.setString(1, id.id());
            loadStmt.setString(2, getAggregateClass().getSimpleName());
            loadStmt.setInt(3, aggregateVersionRequested.version());
            final List<ExecutedByEvent<K>> events = new ArrayList<>(aggregateVersionRequested.version());
            try (final ResultSet resultSet = loadStmt.executeQuery()) {
                while (resultSet.next()) {
                    final OwnedBy ownedBy = new OwnedBy(resultSet.getString("owned_by"));
                    final ExecutedBy executedBy = new ExecutedByEncoded(resultSet.getString("executed_by"), ownedBy)
                            .to(usernameDecoder);
                    final Decrypted<byte[]> decryptedEventPayload = decryptionService.decrypt(Encrypted.of(resultSet.getBytes("event_payload")), ownedBy);
                    LOGGER.fine(new String(decryptedEventPayload.payload()));
                    final Event<K> event = (Event<K>)
                            objectMapper.readValue(decryptedEventPayload.payload(),
                                    eventClazzDiscovery.from(resultSet.getString("event_type")));
                    events.add(new ExecutedByEvent<>(event, executedBy));
                }
            } catch (final ClassNotFoundException | JacksonException | DecryptionException exception) {
                throw new EventStoreException(exception);
            }
            return events;
        } catch (final SQLException exception) {
            throw new EventStoreException(exception);
        }
    }

    @Override
    public Optional<VersionizedAggregateRoot<A>> findLastVersionById(final K id) {
        Objects.requireNonNull(id);
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement aggregateRootStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT e.last_version AS last_version, e.aggregate_root_payload AS aggregate_root_payload, e.owned_by AS owned_by FROM aggregate_root e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ? ORDER BY e.last_version DESC
                             """)) {
            connection.setAutoCommit(false);
            aggregateRootStmt.setString(1, id.id());
            aggregateRootStmt.setString(2, getAggregateClass().getSimpleName());
            try (final ResultSet aggregateRootStmtResultSet = aggregateRootStmt.executeQuery()) {
                if (aggregateRootStmtResultSet.next()) {
                    final OwnedBy ownedBy = new OwnedBy(aggregateRootStmtResultSet.getString("owned_by"));
                    final Decrypted<byte[]> decryptedEventPayload = decryptionService.decrypt(Encrypted.of(aggregateRootStmtResultSet.getBytes("aggregate_root_payload")), ownedBy);
                    LOGGER.fine(new String(decryptedEventPayload.payload()));
                    final A aggregateRoot = objectMapper.readValue(decryptedEventPayload.payload(), getAggregateClass());
                    return Optional.of(new VersionizedAggregateRoot<>(aggregateRoot,
                            new AggregateVersion(
                                    aggregateRootStmtResultSet.getInt("last_version"))));
                } else {
                    return Optional.empty();
                }
            } catch (final JacksonException | DecryptionException exception) {
                throw new EventStoreException(exception);
            }
        } catch (final SQLException exception) {
            throw new EventStoreException(exception);
        }
    }

    @Override
    public Optional<AggregateVersion> findLastAggregateVersionById(final K id) {
        Objects.requireNonNull(id);
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement aggregateRootStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT e.last_version AS last_version FROM aggregate_root e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ? ORDER BY e.last_version DESC
                             """)) {
            connection.setAutoCommit(false);
            aggregateRootStmt.setString(1, id.id());
            aggregateRootStmt.setString(2, getAggregateClass().getSimpleName());
            try (final ResultSet aggregateRootStmtResultSet = aggregateRootStmt.executeQuery()) {
                if (aggregateRootStmtResultSet.next()) {
                    return Optional.of(new AggregateVersion(aggregateRootStmtResultSet.getInt("last_version")));
                } else {
                    return Optional.empty();
                }
            }
        } catch (final SQLException exception) {
            throw new EventStoreException(exception);
        }
    }

    @Override
    public List<EventMetadata> findEventMetadataByIdOrderByVersionASC(final K id) {
        Objects.requireNonNull(id);
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement findStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT e.aggregate_root_type AS aggregate_root_type, e.event_type AS event_type, e.version AS version, e.stored_at as stored_at, e.owned_by AS owned_by, e.belongs_to AS belongs_to, e.executed_by AS executed_by FROM event e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ? ORDER BY e.version ASC
                             """)) {
            connection.setAutoCommit(false);
            findStmt.setString(1, id.id());
            findStmt.setString(2, getAggregateClass().getSimpleName());
            final List<EventMetadata> eventsMetadata = new ArrayList<>();
            try (final ResultSet resultSet = findStmt.executeQuery()) {
                while (resultSet.next()) {
                    final OwnedBy ownedBy = new OwnedBy(resultSet.getString("owned_by"));
                    final ExecutedBy executedBy = new ExecutedByEncoded(resultSet.getString("executed_by"), ownedBy)
                            .to(usernameDecoder);
                    eventsMetadata.add(new EventMetadata(
                            new AggregateRootType(resultSet.getString("aggregate_root_type")),
                            new EventType(resultSet.getString("event_type")),
                            new AggregateVersion(resultSet.getInt("version")),
                            new StoredAt(resultSet.getTimestamp("stored_at").toInstant()),
                            ownedBy,
                            new BelongsTo(resultSet.getString("belongs_to")),
                            executedBy
                    ));
                }
            }
            return eventsMetadata;
        } catch (final SQLException exception) {
            throw new EventStoreException(exception);
        }
    }

    @Override
    public List<EventMetadata> findEventMetadataByIdAndEventsOrderByVersionASC(final K id, final List<Class<? extends Event<K>>> events) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(events);
        if (events.isEmpty()) {
            return List.of();
        } else {
            try (final Connection connection = dataSource.get().getConnection();
                 final PreparedStatement findStmt = connection.prepareStatement(
                         // language=sql
                         """
                                 SELECT e.aggregate_root_type AS aggregate_root_type, e.event_type AS event_type, e.version AS version, e.stored_at as stored_at, e.owned_by AS owned_by, e.belongs_to AS belongs_to, e.executed_by AS executed_by FROM event e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ? AND event_type = ANY(?::varchar[]) ORDER BY e.version ASC
                                 """)) {
                connection.setAutoCommit(false);
                findStmt.setString(1, id.id());
                findStmt.setString(2, getAggregateClass().getSimpleName());
                final Array eventsArray = connection.createArrayOf("varchar", events.stream()
                        .map(Class::getSimpleName)
                        .toArray(String[]::new));
                findStmt.setArray(3, eventsArray);
                final List<EventMetadata> eventsMetadata = new ArrayList<>();
                try (final ResultSet resultSet = findStmt.executeQuery()) {
                    while (resultSet.next()) {
                        final OwnedBy ownedBy = new OwnedBy(resultSet.getString("owned_by"));
                        final ExecutedBy executedBy = new ExecutedByEncoded(resultSet.getString("executed_by"), ownedBy)
                                .to(usernameDecoder);
                        eventsMetadata.add(new EventMetadata(
                                new AggregateRootType(resultSet.getString("aggregate_root_type")),
                                new EventType(resultSet.getString("event_type")),
                                new AggregateVersion(resultSet.getInt("version")),
                                new StoredAt(resultSet.getTimestamp("stored_at").toInstant()),
                                ownedBy,
                                new BelongsTo(resultSet.getString("belongs_to")),
                                executedBy
                        ));
                    }
                }
                return eventsMetadata;
            } catch (final SQLException exception) {
                throw new EventStoreException(exception);
            }
        }
    }

    @Override
    public boolean hasEventsFor(final K id) {
        Objects.requireNonNull(id);
        try (final Connection connection = dataSource.get().getConnection();
             final PreparedStatement findStmt = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT EXISTS (SELECT 1 FROM event e WHERE e.aggregate_root_id = ? AND e.aggregate_root_type = ?)
                             """)) {
            connection.setAutoCommit(false);
            findStmt.setString(1, id.id());
            findStmt.setString(2, getAggregateClass().getSimpleName());
            try (final ResultSet resultSet = findStmt.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean(1);
                }
                return false;
            }
        } catch (final SQLException exception) {
            throw new EventStoreException(exception);
        }
    }

    abstract protected Class<A> getAggregateClass();
}
