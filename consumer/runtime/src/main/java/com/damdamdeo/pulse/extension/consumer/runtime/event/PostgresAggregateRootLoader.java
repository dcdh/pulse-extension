package com.damdamdeo.pulse.extension.consumer.runtime.event;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRootType;
import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.LastAggregateVersion;
import com.damdamdeo.pulse.extension.core.consumer.DecryptablePayload;
import com.damdamdeo.pulse.extension.core.consumer.FromApplication;
import com.damdamdeo.pulse.extension.core.consumer.SchemaName;
import com.damdamdeo.pulse.extension.core.consumer.event.AggregateRootLoaded;
import com.damdamdeo.pulse.extension.core.consumer.event.AggregateRootLoader;
import com.damdamdeo.pulse.extension.core.consumer.event.AggregateRootLoaderException;
import com.damdamdeo.pulse.extension.core.consumer.event.UnknownAggregateRootException;
import com.damdamdeo.pulse.extension.core.encryption.Decrypted;
import com.damdamdeo.pulse.extension.core.encryption.DecryptionException;
import com.damdamdeo.pulse.extension.core.encryption.DecryptionService;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

@Singleton
@Unremovable
@Reserve
@Priority(0)
public final class PostgresAggregateRootLoader implements AggregateRootLoader<JsonNode> {

    private final DataSource dataSource;
    private final DecryptionService decryptionService;
    private final ObjectMapper objectMapper;

    public PostgresAggregateRootLoader(final DataSource dataSource,
                                       final DecryptionService decryptionService,
                                       final ObjectMapper objectMapper) {
        this.dataSource = Objects.requireNonNull(dataSource);
        this.decryptionService = Objects.requireNonNull(decryptionService);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    @Override
    public AggregateRootLoaded<JsonNode> getByApplicationNamingAndAggregateRootTypeAndAggregateId(final FromApplication fromApplication,
                                                                                                  final AggregateRootType aggregateRootType,
                                                                                                  final AggregateId aggregateId)
            throws UnknownAggregateRootException, AggregateRootLoaderException {
        Objects.requireNonNull(fromApplication);
        Objects.requireNonNull(aggregateRootType);
        Objects.requireNonNull(aggregateId);
        try (final Connection connection = dataSource.getConnection()) {
            try (final PreparedStatement ps = connection.prepareStatement(
                    // language=sql
                    """
                            SELECT last_version, aggregate_root_payload, owned_by, belongs_to FROM %s.aggregate_root
                            WHERE aggregate_root_type = ? AND aggregate_root_id = ?
                            """.formatted(SchemaName.from(fromApplication).name()))) {
                ps.setString(1, aggregateRootType.type());
                ps.setString(2, aggregateId.id());
                try (final ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        final LastAggregateVersion lastAggregateVersion = new LastAggregateVersion(rs.getInt("last_version"));
                        final Encrypted<byte[]> encrypted = Encrypted.of(rs.getBytes("aggregate_root_payload"));
                        final OwnedBy ownedBy = new OwnedBy(rs.getString("owned_by"));
                        DecryptablePayload<JsonNode> decryptablePayload;
                        try {
                            final Decrypted<byte[]> decrypted = decryptionService.decrypt(encrypted, ownedBy);
                            decryptablePayload = DecryptablePayload.ofDecrypted(objectMapper.readTree(decrypted.payload()));
                        } catch (final DecryptionException decryptionException) {
                            decryptablePayload = DecryptablePayload.ofUndecryptable();
                        }
                        final BelongsTo belongsTo = new BelongsTo(rs.getString("belongs_to"));
                        return new AggregateRootLoaded<>(
                                aggregateRootType,
                                aggregateId,
                                lastAggregateVersion,
                                encrypted,
                                decryptablePayload,
                                ownedBy,
                                belongsTo);
                    }
                    throw new UnknownAggregateRootException(aggregateRootType, aggregateId);
                } catch (final JacksonException exception) {
                    throw new AggregateRootLoaderException(aggregateRootType, aggregateId, exception);
                }
            }
        } catch (final SQLException exception) {
            throw new AggregateRootLoaderException(aggregateRootType, aggregateId, exception);
        }
    }
}
