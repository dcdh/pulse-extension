package com.damdamdeo.pulse.extension.traceability.runtime;

import com.damdamdeo.pulse.extension.core.AggregateVersion;
import com.damdamdeo.pulse.extension.core.ApplicationNamingProvider;
import com.damdamdeo.pulse.extension.core.connectionidentifier.AnyIdentifiable;
import com.damdamdeo.pulse.extension.core.consumer.AnyAggregateId;
import com.damdamdeo.pulse.extension.core.consumer.SchemaName;
import com.damdamdeo.pulse.extension.core.event.EventType;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByHashed;
import com.damdamdeo.pulse.extension.core.pagination.Page;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;
import com.damdamdeo.pulse.extension.core.traceability.*;
import com.damdamdeo.pulse.extension.core.traceability.nboftimes.*;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@ApplicationScoped
@Unremovable
public class JdbcPostgresInvolvedFinderRepository implements InvolvedFinderRepository {

    private final DataSource dataSource;
    private final SchemaName schemaName;

    public JdbcPostgresInvolvedFinderRepository(final DataSource dataSource,
                                                final ApplicationNamingProvider applicationNamingProvider) {
        this.dataSource = Objects.requireNonNull(dataSource);
        this.schemaName = SchemaName.from(applicationNamingProvider.provide());
    }

    @Override
    public EncodedAggregateIdInvolved findBy(final Identifiable identifiable, final Pagination pagination)
            throws TraceRepositoryException {
        Objects.requireNonNull(identifiable);
        Objects.requireNonNull(pagination);
        try (final Connection connection = dataSource.getConnection();
             // language=sql
             final PreparedStatement countPreparedStatement = connection.prepareStatement(
                     """
                             SELECT COUNT(td.*) AS count
                             FROM %1$s.traceability_details td
                             JOIN %1$s.traceability_details_traceability_identifiable tdti
                               ON tdti.traceability_details_id = td.trace_id
                             JOIN %1$s.traceability_identifiable ti
                               ON ti.identifiable = tdti.traceability_identifiable_identifiable
                               AND ti.executed_by_encoded_id = tdti.traceability_identifiable_executed_by_encoded_id
                             LEFT JOIN %1$s.traceability_aggregate_events tae
                               ON tae.traceability_trace_id = td.trace_id
                             WHERE ti.identifiable LIKE ?
                             """.formatted(schemaName.name()));
             // language=sql
             final PreparedStatement selectPreparedStatement = connection.prepareStatement("""
                     SELECT
                       td.trace_id AS trace_id,
                       td.correlation_id AS correlation_id,
                       td.source_value AS source_value,
                       td.execution_status AS execution_status,
                       td.from_value AS from_value,
                       td.executed_at AS executed_at,
                       ti.identifiable as identifiable,
                       ti.link_to_aggregate_root_id as link_to_aggregate_root_id,
                       ti.command_nb_of_times as command_nb_of_times,
                       ti.command_unauthorized_nb_of_times as command_unauthorized_nb_of_times,
                       ti.command_business_failed_nb_of_times as command_business_failed_nb_of_times,
                       ti.query_nb_of_times as query_nb_of_times,
                       ti.query_unauthorized_nb_of_times as query_unauthorized_nb_of_times,
                       ti.traceability_nb_of_times as traceability_nb_of_times,
                       ebe.executed_by_hashed AS executed_by_hashed,
                       ebe.executed_by_encoded AS executed_by_encoded,
                       ebe.owned_by AS owned_by,
                       tae.event_type AS event_type,
                       tae.aggregate_version AS aggregate_version
                     FROM %1$s.traceability_details td
                     JOIN %1$s.traceability_details_traceability_identifiable tdti
                       ON tdti.traceability_details_id = td.trace_id
                     JOIN %1$s.traceability_identifiable ti
                       ON ti.identifiable = tdti.traceability_identifiable_identifiable
                       AND ti.executed_by_encoded_id = tdti.traceability_identifiable_executed_by_encoded_id
                     JOIN %1$s.executed_by_encoded ebe
                       ON ebe.id = ti.executed_by_encoded_id
                     LEFT JOIN %1$s.traceability_aggregate_events tae
                       ON tae.traceability_trace_id = td.trace_id
                     WHERE ti.identifiable LIKE ?
                     ORDER BY td.trace_id ASC, tae.aggregate_version ASC
                     LIMIT ? OFFSET ?
                     """.formatted(schemaName.name()))) {
            if (pagination.loadAll()) {
                selectPreparedStatement.setString(1, identifiable.id());
                selectPreparedStatement.setNull(2, Types.INTEGER);
                selectPreparedStatement.setLong(3, 0);
                final List<EncodedDetailedInvolved> content = new ArrayList<>();
                final Set<EncodedNbOfExecutions> nbOfExecutions = new HashSet<>();
                try (final ResultSet select = selectPreparedStatement.executeQuery()) {
                    while (select.next()) {
                        final EncodedActor encodedActor = new EncodedActor(
                                new ExecutedByHashed(select.getString("executed_by_hashed")),
                                new ExecutedByEncoded(select.getString("executed_by_encoded"),
                                        new OwnedBy(select.getString("owned_by")))
                        );
                        final EncodedNbOfExecutions encodedNbOfExecutions = new EncodedNbOfExecutions(
                                encodedActor,
                                new CommandNbOfTimes(select.getInt("command_nb_of_times")),
                                new CommandUnauthorizedNbOfTimes(select.getInt("command_unauthorized_nb_of_times")),
                                new CommandBusinessFailedNbOfTimes(select.getInt("command_business_failed_nb_of_times")),
                                new QueryNbOfTimes(select.getInt("query_nb_of_times")),
                                new QueryUnauthorizedNbOfTimes(select.getInt("query_unauthorized_nb_of_times")),
                                new TraceabilityNbOfTimes(select.getInt("traceability_nb_of_times"))
                        );
                        content.add(new EncodedDetailedInvolved(
                                new TraceId(select.getLong("trace_id")),
                                new CorrelationId(select.getLong("correlation_id")),
                                new AnyIdentifiable(select.getString("identifiable")),
                                new AnyAggregateId(select.getString("link_to_aggregate_root_id")),
                                encodedActor,
                                Optional.ofNullable(select.getString("event_type")).map(EventType::new).orElse(null),
                                Optional.ofNullable(select.getObject("aggregate_version") != null ? select.getInt("aggregate_version") : null)
                                        .map(AggregateVersion::new).orElse(null),
                                Source.values()[select.getInt("source_value")],
                                ExecutionStatus.values()[select.getInt("execution_status")],
                                new From(select.getString("from_value")),
                                new ExecutedAt(select.getTimestamp("executed_at").toInstant()),
                                encodedNbOfExecutions
                        ));
                        nbOfExecutions.add(encodedNbOfExecutions);
                    }
                }
                return new EncodedAggregateIdInvolved(identifiable, new Page<>(content, pagination, content.size()), nbOfExecutions);
            } else {
                countPreparedStatement.setString(1, identifiable.id());
                selectPreparedStatement.setString(1, identifiable.id());
                selectPreparedStatement.setLong(2, pagination.size());
                selectPreparedStatement.setLong(3, pagination.offset());
                try (final ResultSet count = countPreparedStatement.executeQuery();
                     final ResultSet select = selectPreparedStatement.executeQuery()) {
                    count.next();
                    final long totalElements = count.getLong("count");
                    final List<EncodedDetailedInvolved> content = new ArrayList<>(pagination.size());
                    final Set<EncodedNbOfExecutions> nbOfExecutions = new HashSet<>();
                    while (select.next()) {
                        final EncodedActor encodedActor = new EncodedActor(
                                new ExecutedByHashed(select.getString("executed_by_hashed")),
                                new ExecutedByEncoded(select.getString("executed_by_encoded"),
                                        new OwnedBy(select.getString("owned_by")))
                        );
                        final EncodedNbOfExecutions encodedNbOfExecutions = new EncodedNbOfExecutions(
                                encodedActor,
                                new CommandNbOfTimes(select.getInt("command_nb_of_times")),
                                new CommandUnauthorizedNbOfTimes(select.getInt("command_unauthorized_nb_of_times")),
                                new CommandBusinessFailedNbOfTimes(select.getInt("command_business_failed_nb_of_times")),
                                new QueryNbOfTimes(select.getInt("query_nb_of_times")),
                                new QueryUnauthorizedNbOfTimes(select.getInt("query_unauthorized_nb_of_times")),
                                new TraceabilityNbOfTimes(select.getInt("traceability_nb_of_times"))
                        );
                        content.add(new EncodedDetailedInvolved(
                                new TraceId(select.getLong("trace_id")),
                                new CorrelationId(select.getLong("correlation_id")),
                                new AnyIdentifiable(select.getString("identifiable")),
                                new AnyAggregateId(select.getString("link_to_aggregate_root_id")),
                                encodedActor,
                                Optional.ofNullable(select.getString("event_type")).map(EventType::new).orElse(null),
                                Optional.ofNullable(select.getObject("aggregate_version") != null ? select.getInt("aggregate_version") : null)
                                        .map(AggregateVersion::new).orElse(null),
                                Source.values()[select.getInt("source_value")],
                                ExecutionStatus.values()[select.getInt("execution_status")],
                                new From(select.getString("from_value")),
                                new ExecutedAt(select.getTimestamp("executed_at").toInstant()),
                                encodedNbOfExecutions
                        ));
                        nbOfExecutions.add(encodedNbOfExecutions);
                    }
                    return new EncodedAggregateIdInvolved(identifiable, new Page<>(content, pagination, totalElements), nbOfExecutions);
                }
            }
        } catch (final SQLException exception) {
            throw new TraceRepositoryException(exception);
        }
    }

    @Override
    public EncodedExecutedByInvolved findBy(final ExecutedByHashed executedByHashed, final Pagination pagination) throws TraceRepositoryException {
        Objects.requireNonNull(executedByHashed);
        Objects.requireNonNull(pagination);
        try (final Connection connection = dataSource.getConnection();
             // language=sql
             final PreparedStatement countPreparedStatement = connection.prepareStatement(
                     """                     
                             SELECT COUNT(td.*) AS count
                             FROM %1$s.traceability_details td
                             JOIN %1$s.traceability_details_traceability_identifiable tdti
                               ON tdti.traceability_details_id = td.trace_id
                             JOIN %1$s.traceability_identifiable ti
                               ON ti.identifiable = tdti.traceability_identifiable_identifiable
                               AND ti.executed_by_encoded_id = tdti.traceability_identifiable_executed_by_encoded_id
                             JOIN %1$s.executed_by_encoded ebe
                               ON ebe.id = ti.executed_by_encoded_id
                             LEFT JOIN %1$s.traceability_aggregate_events tae
                               ON tae.traceability_trace_id = td.trace_id
                             WHERE ebe.executed_by_hashed = ?
                             """.formatted(schemaName.name()));
             // language=sql
             final PreparedStatement selectPreparedStatement = connection.prepareStatement("""
                     SELECT
                         td.trace_id AS trace_id,
                         td.correlation_id AS correlation_id,
                         td.source_value AS source_value,
                         td.execution_status AS execution_status,
                         td.from_value AS from_value,
                         td.executed_at AS executed_at,
                         ti.identifiable AS identifiable,
                         ti.link_to_aggregate_root_id as link_to_aggregate_root_id,
                         ti.command_nb_of_times as command_nb_of_times,
                         ti.command_unauthorized_nb_of_times as command_unauthorized_nb_of_times,
                         ti.command_business_failed_nb_of_times as command_business_failed_nb_of_times,
                         ti.query_nb_of_times as query_nb_of_times,
                         ti.query_unauthorized_nb_of_times as query_unauthorized_nb_of_times,
                         ti.traceability_nb_of_times as traceability_nb_of_times,
                         ebe.executed_by_hashed AS executed_by_hashed,
                         ebe.executed_by_encoded AS executed_by_encoded,
                         ebe.owned_by AS owned_by,
                         tae.event_type AS event_type,
                         tae.aggregate_version AS aggregate_version
                     FROM %1$s.traceability_details td
                     JOIN %1$s.traceability_details_traceability_identifiable tdti
                       ON tdti.traceability_details_id = td.trace_id
                     JOIN %1$s.traceability_identifiable ti
                       ON ti.identifiable = tdti.traceability_identifiable_identifiable
                       AND ti.executed_by_encoded_id = tdti.traceability_identifiable_executed_by_encoded_id
                     JOIN %1$s.executed_by_encoded ebe
                       ON ebe.id = ti.executed_by_encoded_id
                     LEFT JOIN %1$s.traceability_aggregate_events tae
                       ON tae.traceability_trace_id = td.trace_id
                     WHERE ebe.executed_by_hashed = ?
                     ORDER BY td.trace_id ASC, tae.aggregate_version ASC
                     LIMIT ? OFFSET ?
                     """.formatted(schemaName.name()))) {
            if (pagination.loadAll()) {
                selectPreparedStatement.setString(1, executedByHashed.hashed());
                selectPreparedStatement.setNull(2, Types.INTEGER);
                selectPreparedStatement.setLong(3, 0);
                final List<EncodedDetailedInvolved> content = new ArrayList<>();
                try (final ResultSet select = selectPreparedStatement.executeQuery()) {
                    while (select.next()) {
                        final EncodedActor encodedActor = new EncodedActor(
                                new ExecutedByHashed(select.getString("executed_by_hashed")),
                                new ExecutedByEncoded(select.getString("executed_by_encoded"),
                                        new OwnedBy(select.getString("owned_by")))
                        );
                        content.add(new EncodedDetailedInvolved(
                                new TraceId(select.getLong("trace_id")),
                                new CorrelationId(select.getLong("correlation_id")),
                                new AnyIdentifiable(select.getString("identifiable")),
                                new AnyAggregateId(select.getString("link_to_aggregate_root_id")),
                                encodedActor,
                                Optional.ofNullable(select.getString("event_type")).map(EventType::new).orElse(null),
                                Optional.ofNullable(select.getObject("aggregate_version") != null ? select.getInt("aggregate_version") : null)
                                        .map(AggregateVersion::new).orElse(null),
                                Source.values()[select.getInt("source_value")],
                                ExecutionStatus.values()[select.getInt("execution_status")],
                                new From(select.getString("from_value")),
                                new ExecutedAt(select.getTimestamp("executed_at").toInstant()),
                                new EncodedNbOfExecutions(
                                        encodedActor,
                                        new CommandNbOfTimes(select.getInt("command_nb_of_times")),
                                        new CommandUnauthorizedNbOfTimes(select.getInt("command_unauthorized_nb_of_times")),
                                        new CommandBusinessFailedNbOfTimes(select.getInt("command_business_failed_nb_of_times")),
                                        new QueryNbOfTimes(select.getInt("query_nb_of_times")),
                                        new QueryUnauthorizedNbOfTimes(select.getInt("query_unauthorized_nb_of_times")),
                                        new TraceabilityNbOfTimes(select.getInt("traceability_nb_of_times"))
                                )
                        ));
                    }
                }
                return new EncodedExecutedByInvolved(new Page<>(content, pagination, content.size()));
            } else {
                countPreparedStatement.setString(1, executedByHashed.hashed());
                selectPreparedStatement.setString(1, executedByHashed.hashed());
                selectPreparedStatement.setLong(2, pagination.size());
                selectPreparedStatement.setLong(3, pagination.offset());
                try (final ResultSet count = countPreparedStatement.executeQuery();
                     final ResultSet select = selectPreparedStatement.executeQuery()) {
                    count.next();
                    final long totalElements = count.getLong("count");
                    final List<EncodedDetailedInvolved> content = new ArrayList<>(pagination.size());
                    while (select.next()) {
                        final EncodedActor encodedActor = new EncodedActor(
                                new ExecutedByHashed(select.getString("executed_by_hashed")),
                                new ExecutedByEncoded(select.getString("executed_by_encoded"),
                                        new OwnedBy(select.getString("owned_by")))
                        );
                        content.add(new EncodedDetailedInvolved(
                                new TraceId(select.getLong("trace_id")),
                                new CorrelationId(select.getLong("correlation_id")),
                                new AnyIdentifiable(select.getString("identifiable")),
                                new AnyAggregateId(select.getString("link_to_aggregate_root_id")),
                                encodedActor,
                                Optional.ofNullable(select.getString("event_type")).map(EventType::new).orElse(null),
                                Optional.ofNullable(select.getObject("aggregate_version") != null ? select.getInt("aggregate_version") : null)
                                        .map(AggregateVersion::new).orElse(null),
                                Source.values()[select.getInt("source_value")],
                                ExecutionStatus.values()[select.getInt("execution_status")],
                                new From(select.getString("from_value")),
                                new ExecutedAt(select.getTimestamp("executed_at").toInstant()),
                                new EncodedNbOfExecutions(
                                        encodedActor,
                                        new CommandNbOfTimes(select.getInt("command_nb_of_times")),
                                        new CommandUnauthorizedNbOfTimes(select.getInt("command_unauthorized_nb_of_times")),
                                        new CommandBusinessFailedNbOfTimes(select.getInt("command_business_failed_nb_of_times")),
                                        new QueryNbOfTimes(select.getInt("query_nb_of_times")),
                                        new QueryUnauthorizedNbOfTimes(select.getInt("query_unauthorized_nb_of_times")),
                                        new TraceabilityNbOfTimes(select.getInt("traceability_nb_of_times"))
                                )
                        ));
                    }
                    return new EncodedExecutedByInvolved(new Page<>(content, pagination, totalElements));
                }
            }
        } catch (final SQLException exception) {
            throw new TraceRepositoryException(exception);
        }
    }
}
