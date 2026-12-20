package com.damdamdeo.pulse.extension.consumer;

import com.damdamdeo.pulse.extension.common.runtime.encryption.OpenPGPEncryptionService;
import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.connecteduser.UsernameEncoded;
import com.damdamdeo.pulse.extension.core.consumer.CdcTopicNaming;
import com.damdamdeo.pulse.extension.core.consumer.FromApplication;
import com.damdamdeo.pulse.extension.core.consumer.SchemaName;
import com.damdamdeo.pulse.extension.core.consumer.Table;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.encryption.EncryptionException;
import com.damdamdeo.pulse.extension.core.encryption.Passphrase;
import com.damdamdeo.pulse.extension.core.event.Event;
import com.damdamdeo.pulse.extension.core.event.EventType;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.event.StoredAt;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.UnableToEncodeException;
import com.damdamdeo.pulse.extension.core.executedby.UsernameEncoder;
import io.quarkus.kafka.client.serialization.ObjectMapperSerializer;
import io.smallrye.reactive.messaging.kafka.companion.ProducerBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.eclipse.microprofile.config.ConfigProvider;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.*;
import java.util.Map;
import java.util.UUID;

import static org.apache.kafka.clients.CommonClientConfigs.BOOTSTRAP_SERVERS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG;

@ApplicationScoped
public class Producer {

    public static final Passphrase PASSPHRASE = new Passphrase("7-YP@28iVU(_#@S%tMrOG6RLQ07ilj&&".toCharArray());

    @Inject
    DataSource dataSource;

    @Inject
    OpenPGPEncryptionService openPGPEncryptionService;

    // TODO support chaining events
    public <A extends AggregateRoot<?, ?>, B extends Event<?>> Response produceEvent(final String target,
                                                                                     final FromApplication fromApplication,
                                                                                     final String aggregateRootPayload,
                                                                                     final String eventPayload,
                                                                                     final AggregateId aggregateId,
                                                                                     final OwnedBy ownedBy,
                                                                                     final ExecutedBy executedBy,
                                                                                     final BelongsTo belongsTo,
                                                                                     final Class<A> aggregateRootClass,
                                                                                     final Class<B> eventClass) throws UnableToEncodeException, EncryptionException {
        // from PostgresAggregateRootLoaderTest#shouldReturnAggregate
        // Given
        final Encrypted<byte[]> encryptedAggregate = openPGPEncryptionService.encrypt(new ByteArrayInputStream(aggregateRootPayload.getBytes(StandardCharsets.UTF_8)),
                PASSPHRASE, encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });
        // language=sql
        final String aggregateRootSql = """
                    INSERT INTO %s.aggregate_root (aggregate_root_type, aggregate_root_id, last_version, aggregate_root_payload, owned_by, belongs_to)
                    VALUES (?, ?, ?, ?, ?, ?)
                """.formatted(SchemaName.from(fromApplication).name());
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(aggregateRootSql)) {
            ps.setString(1, aggregateRootClass.getSimpleName());
            ps.setString(2, aggregateId.id());
            ps.setLong(3, 1);
            ps.setBytes(4, encryptedAggregate.payload());
            ps.setString(5, ownedBy.id());
            ps.setString(6, belongsTo.id());
            ps.executeUpdate();
        } catch (final SQLException sqlException) {
            throw new RuntimeException(sqlException);
        }

        final Encrypted<byte[]> encrypted = openPGPEncryptionService.encrypt(new ByteArrayInputStream(eventPayload.getBytes(StandardCharsets.UTF_8)),
                PASSPHRASE, encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });

        // When
        new ProducerBuilder<>(
                Map.of(
                        BOOTSTRAP_SERVERS_CONFIG, ConfigProvider.getConfig().getValue("kafka.bootstrap.servers", String.class),
                        AUTO_OFFSET_RESET_CONFIG, "latest",
                        ProducerConfig.CLIENT_ID_CONFIG, "companion-" + UUID.randomUUID()),
                Duration.ofSeconds(10), new ObjectMapperSerializer<JsonNodeEventKey>(), new ObjectMapperSerializer<JsonNodeEventValue>())
                .fromRecords(new ProducerRecord<>(CdcTopicNaming.from(fromApplication, Table.EVENT).name(),
                        new JsonNodeEventKey(aggregateRootClass.getSimpleName(), aggregateId.id(), 0),
                        new JsonNodeEventValue(
                                new StoredAt(ZonedDateTime.of(LocalDate.of(1970, Month.JANUARY, 12), LocalTime.of(13, 46, 40), ZoneOffset.UTC).toInstant()),
                                EventType.from(eventClass),
                                encrypted.payload(),
                                ownedBy,
                                belongsTo,
                                executedBy.encode((UsernameEncoder) (username, ownedBy1) -> new UsernameEncoded("encoded" + username.username()), ownedBy))));// TestUsernameEncoder
        return new Response(encryptedAggregate, encrypted);
    }

    // TODO support chaining events
    public <A extends AggregateRoot<?, ?>> Encrypted<byte[]> produceAggregateRoot(final String target,
                                                                                  final FromApplication fromApplication,
                                                                                  final String aggregateRootPayload,
                                                                                  final AggregateId aggregateId,
                                                                                  final OwnedBy ownedBy,
                                                                                  final BelongsTo belongsTo,
                                                                                  final Class<A> aggregateRootClass) throws EncryptionException {
        // Given
        final Encrypted<byte[]> encryptedAggregate = openPGPEncryptionService.encrypt(new ByteArrayInputStream(aggregateRootPayload.getBytes(StandardCharsets.UTF_8)),
                PASSPHRASE, encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });
        // language=sql
        final String aggregateRootSql = """
                    INSERT INTO %s.aggregate_root (aggregate_root_type, aggregate_root_id, last_version, aggregate_root_payload, owned_by, belongs_to)
                    VALUES (?, ?, ?, ?, ?, ?)
                """.formatted(SchemaName.from(fromApplication).name());
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(aggregateRootSql)) {
            ps.setString(1, aggregateRootClass.getSimpleName());
            ps.setString(2, aggregateId.id());
            ps.setLong(3, 1);
            ps.setBytes(4, encryptedAggregate.payload());
            ps.setString(5, ownedBy.id());
            ps.setString(6, belongsTo.id());
            ps.executeUpdate();
        } catch (final SQLException sqlException) {
            throw new RuntimeException(sqlException);
        }

        // When
        final Encrypted<byte[]> encrypted = openPGPEncryptionService.encrypt(new ByteArrayInputStream(aggregateRootPayload.getBytes(StandardCharsets.UTF_8)),
                PASSPHRASE, encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });

        new ProducerBuilder<>(
                Map.of(
                        BOOTSTRAP_SERVERS_CONFIG, ConfigProvider.getConfig().getValue("kafka.bootstrap.servers", String.class),
                        AUTO_OFFSET_RESET_CONFIG, "latest",
                        ProducerConfig.CLIENT_ID_CONFIG, "companion-" + UUID.randomUUID()),
                Duration.ofSeconds(10), new ObjectMapperSerializer<JsonNodeAggregateRootKey>(), new ObjectMapperSerializer<JsonNodeAggregateRootValue>())
                .fromRecords(new ProducerRecord<>(CdcTopicNaming.from(fromApplication, Table.AGGREGATE_ROOT).name(),
                        new JsonNodeAggregateRootKey(aggregateRootClass.getSimpleName(), aggregateId.id(), 0),
                        new JsonNodeAggregateRootValue(1L,
                                encrypted.payload(),
                                ownedBy.id(),
                                belongsTo.id())));
        return encrypted;
    }
}
