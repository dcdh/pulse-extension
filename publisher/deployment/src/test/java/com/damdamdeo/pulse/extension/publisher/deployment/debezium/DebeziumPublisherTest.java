package com.damdamdeo.pulse.extension.publisher.deployment.debezium;

import com.damdamdeo.pulse.extension.common.runtime.encryption.OpenPGPEncryptionService;
import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.encryption.EncryptionException;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.publisher.*;
import com.damdamdeo.pulse.extension.publisher.Record;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class DebeziumPublisherTest extends AbstractPublisherTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withConfigurationResource("application.properties");

    @Inject
    DataSource dataSource;

    @Inject
    Consumer consumer;

    @Inject
    OpenPGPEncryptionService openPGPEncryptionService;

    @Test
    void shouldConsumeFromTEventKafkaTopic() throws EncryptionException {
        // Given
        final Timestamp givenStoredAt = Timestamp.from(Instant.ofEpochMilli(1_000_000_000L));
        final Encrypted<byte[]> encrypted = openPGPEncryptionService.encrypt(
                // language=json
                new ByteArrayInputStream("""
                        {
                          "description": "lorem ipsum",
                          "status": "DONE",
                          "important": false
                        }
                        """.getBytes(StandardCharsets.UTF_8)), PassphraseSample.PASSPHRASE_1,
                encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });
        // language=sql
        final String sql = """
                INSERT INTO event (aggregate_root_id, aggregate_root_type, version, stored_at, event_type, event_payload, owned_by, belongs_to, executed_by) 
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement eventPreparedStatement = connection.prepareStatement(sql)) {
            eventPreparedStatement.setString(1, TodoId.USER_1_TODO_1.id());
            eventPreparedStatement.setString(2, "Todo");
            eventPreparedStatement.setLong(3, 0);
            eventPreparedStatement.setObject(4, givenStoredAt);
            eventPreparedStatement.setString(5, "NewTodoCreated");
            eventPreparedStatement.setBytes(6, encrypted.payload());
            eventPreparedStatement.setString(7, OwnedBy.from(UserId.USER_1).id());
            eventPreparedStatement.setString(8, BelongsTo.from(TodoId.USER_1_TODO_1).id());
            eventPreparedStatement.setString(9, "EU:encodedbob");
            eventPreparedStatement.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }

        // When
        final List<Record<JsonNodeEventKey, JsonNodeEventValue>> records = consumer.consumeFromTEvent();
        final Headers headers = records.getFirst().getHeaders();
        final List<String> headersName = Stream.of(headers.toArray()).map(Header::key).toList();
        // Then
        assertAll(
                () -> assertThat(headersName).containsExactly(
                        "__debezium.context.connectorLogicalName",
                        "__debezium.context.taskId",
                        "__debezium.context.connectorName",
                        "__debezium.context.runId",
                        "__source_version",
                        "__source_connector",
                        "__source_name",
                        "__source_ts_ms",
                        "__source_db",
                        "__source_schema",
                        "__source_table",
                        "__source_txId",
                        "__source_lsn"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.connectorLogicalName")).containsExactly("pulse"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.taskId")).containsExactly("0"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.connectorName")).containsExactly("postgresql"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.runId")).isNotEmpty(),
                () -> assertThat(getValuesByKey(headers, "__source_version")).containsExactly("3.5.0.Final"),
                () -> assertThat(getValuesByKey(headers, "__source_connector")).containsExactly("postgresql"),
                () -> assertThat(getValuesByKey(headers, "__source_name")).containsExactly("pulse"),
                () -> assertThat(getValuesByKey(headers, "__source_ts_ms")).hasSize(1),
                () -> assertThat(getValuesByKey(headers, "__source_db")).containsExactly("quarkus"),
                () -> assertThat(getValuesByKey(headers, "__source_schema")).containsExactly("todo_taking"),
                () -> assertThat(getValuesByKey(headers, "__source_table")).containsExactly("event"),
                () -> assertThat(getValuesByKey(headers, "__source_txId")).hasSize(1),
                () -> assertThat(getValuesByKey(headers, "__source_lsn")).hasSize(1),
                () -> assertThat(records.size()).isEqualTo(1L),
                () -> Assertions.assertThat(records.getFirst().getKey()).isEqualTo(new JsonNodeEventKey("Todo",
                        TodoId.USER_1_TODO_1.id(), 0)),
                () -> Assertions.assertThat(records.getFirst().getValue()).isEqualTo(new JsonNodeEventValue(
                        ZonedDateTime.of(LocalDate.of(1970, Month.JANUARY, 12), LocalTime.of(13, 46, 40), ZoneOffset.UTC),// I do not understand the added part ...
                        "NewTodoCreated", encrypted.payload(), OwnedBy.from(UserId.USER_1).id(), BelongsTo.from(TodoId.USER_1_TODO_1).id(), "EU:encodedbob")));
    }

    @Test
    void shouldConsumeFromTAggregateRootKafkaTopic() throws EncryptionException {
        // Given
        final Encrypted<byte[]> encrypted = openPGPEncryptionService.encrypt(
                // language=json
                new ByteArrayInputStream("""
                        {
                          "id": "U000001-T000001",
                          "description": "lorem ipsum",
                          "status": "DONE",
                          "important": false
                        }
                        """.getBytes(StandardCharsets.UTF_8)), PassphraseSample.PASSPHRASE_1,
                encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });
        // language=sql
        final String sql = """
                    INSERT INTO aggregate_root (aggregate_root_id, aggregate_root_type, last_version, aggregate_root_payload, owned_by, belongs_to)
                    VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, TodoId.USER_1_TODO_1.id());
            ps.setString(2, TodoAggregateRoot.class.getSimpleName());
            ps.setLong(3, 1);
            ps.setBytes(4, encrypted.payload());
            ps.setString(5, OwnedBy.from(UserId.USER_1).id());
            ps.setString(6, BelongsTo.from(TodoId.USER_1_TODO_1).id());
            ps.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }

        // When
        final List<Record<JsonNodeAggregateRootKey, JsonNodeAggregateRootValue>> records = consumer.consumeFromTAggregateRoot();
        final Headers headers = records.getFirst().getHeaders();
        final List<String> headersName = Stream.of(headers.toArray()).map(Header::key).toList();
        // Then
        assertAll(
                () -> assertThat(headersName).containsExactly(
                        "__debezium.context.connectorLogicalName",
                        "__debezium.context.taskId",
                        "__debezium.context.connectorName",
                        "__debezium.context.runId",
                        "__source_version",
                        "__source_connector",
                        "__source_name",
                        "__source_ts_ms",
                        "__source_db",
                        "__source_schema",
                        "__source_table",
                        "__source_txId",
                        "__source_lsn"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.connectorLogicalName")).containsExactly("pulse"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.taskId")).containsExactly("0"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.connectorName")).containsExactly("postgresql"),
                () -> assertThat(getValuesByKey(headers, "__debezium.context.runId")).isNotEmpty(),
                () -> assertThat(getValuesByKey(headers, "__source_version")).containsExactly("3.5.0.Final"),
                () -> assertThat(getValuesByKey(headers, "__source_connector")).containsExactly("postgresql"),
                () -> assertThat(getValuesByKey(headers, "__source_name")).containsExactly("pulse"),
                () -> assertThat(getValuesByKey(headers, "__source_ts_ms")).hasSize(1),
                () -> assertThat(getValuesByKey(headers, "__source_db")).containsExactly("quarkus"),
                () -> assertThat(getValuesByKey(headers, "__source_schema")).containsExactly("todo_taking"),
                () -> assertThat(getValuesByKey(headers, "__source_table")).containsExactly("aggregate_root"),
                () -> assertThat(getValuesByKey(headers, "__source_txId")).hasSize(1),
                () -> assertThat(getValuesByKey(headers, "__source_lsn")).hasSize(1),
                () -> assertThat(records.size()).isEqualTo(1L),
                () -> Assertions.assertThat(records.getFirst().getKey()).isEqualTo(new JsonNodeAggregateRootKey("TodoAggregateRoot",
                        TodoId.USER_1_TODO_1.id())),
                () -> Assertions.assertThat(records.getFirst().getValue()).isEqualTo(new JsonNodeAggregateRootValue(1L,
                        encrypted.payload(), OwnedBy.from(UserId.USER_1).id(), BelongsTo.from(TodoId.USER_1_TODO_1).id())));
    }

    private static List<String> getValuesByKey(final Headers headers, final String key) {
        final List<String> values = new ArrayList<>();
        final Iterator<Header> iterator = headers.headers(key).iterator();
        while (iterator.hasNext()) {
            final Header header = iterator.next();
            values.add(new String(header.value()));
        }
        return values;
    }

}
