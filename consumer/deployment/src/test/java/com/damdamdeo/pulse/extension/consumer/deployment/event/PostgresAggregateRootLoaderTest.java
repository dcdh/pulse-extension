package com.damdamdeo.pulse.extension.consumer.deployment.event;

import com.damdamdeo.pulse.extension.common.runtime.encryption.OpenPGPEncryptionService;
import com.damdamdeo.pulse.extension.consumer.deployment.AbstractConsumerTest;
import com.damdamdeo.pulse.extension.consumer.runtime.event.PostgresAggregateRootLoader;
import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.consumer.AnyAggregateId;
import com.damdamdeo.pulse.extension.core.consumer.DecryptablePayload;
import com.damdamdeo.pulse.extension.core.consumer.FromApplication;
import com.damdamdeo.pulse.extension.core.consumer.event.AggregateRootLoaded;
import com.damdamdeo.pulse.extension.core.consumer.event.UnknownAggregateRootException;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.encryption.EncryptionException;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PostgresAggregateRootLoaderTest extends AbstractConsumerTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(javaArchive -> javaArchive.addClass(StatisticsEventHandler.class))
            .overrideConfigKey("quarkus.vault.devservices.enabled", "false")
            .withConfigurationResource("application.properties");

    @Inject
    PostgresAggregateRootLoader postgresAggregateRootLoader;

    @Inject
    OpenPGPEncryptionService openPGPEncryptionService;

    @Inject
    DataSource dataSource;

    @Inject
    ObjectMapper objectMapper;

    @Test
    void shouldThrowUnknownAggregateRootExceptionWhenAggregateDoesNotExists() {
        // Given
        final FromApplication givenFromApplication = new FromApplication(new ApplicationNaming("TodoTaking"));
        final AggregateRootType givenAggregateRootType = AggregateRootType.from(TodoAggregateRoot.class);
        final AggregateId givenAggregateId = new AnyAggregateId("Damien-Unknown");

        // When
        assertThatThrownBy(() ->
                postgresAggregateRootLoader.getByApplicationNamingAndAggregateRootTypeAndAggregateId(
                        givenFromApplication, givenAggregateRootType, givenAggregateId))
                .isExactlyInstanceOf(UnknownAggregateRootException.class)
                .hasFieldOrPropertyWithValue("aggregateRootType", AggregateRootType.from(TodoAggregateRoot.class))
                .hasFieldOrPropertyWithValue("aggregateId", new AnyAggregateId("Damien-Unknown"));
    }

    @Test
    void shouldReturnAggregate() throws EncryptionException {
        // Given
        // language=json
        final String payload = """
                {
                  "id": "U000001-T000001",
                  "description": "lorem ipsum",
                  "status": "DONE",
                  "important": false
                }
                """;
        final Encrypted<byte[]> encrypted = openPGPEncryptionService.encrypt(new ByteArrayInputStream(payload.getBytes(StandardCharsets.UTF_8)),
                PassphraseSample.PASSPHRASE_1,
                encryptedPayload -> {
                    try (final InputStream payload1 = encryptedPayload.payload()) {
                        return Encrypted.of(payload1.readAllBytes());
                    }
                });
        // language=sql
        final String sql = """
                    INSERT INTO todo_taking.aggregate_root (aggregate_root_id, aggregate_root_type, last_version, aggregate_root_payload, owned_by, belongs_to)
                    VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, TodoId.USER_1_TODO_1.id());
            ps.setString(2, TodoAggregateRoot.class.getSimpleName());
            ps.setLong(3, 1);
            ps.setBytes(4, encrypted.payload());
            ps.setString(5, OwnedBy.from(UserId.USER_1).id());
            ps.setString(6, BelongsTo.from(UserId.USER_1).id());
            ps.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }
        final FromApplication givenFromApplication = new FromApplication(new ApplicationNaming("TodoTaking"));
        final AggregateRootType givenAggregateRootType = AggregateRootType.from(TodoAggregateRoot.class);
        final AggregateId givenAggregateId = new AnyAggregateId(TodoId.USER_1_TODO_1.id());

        // When
        final AggregateRootLoaded<JsonNode> byAggregateRootTypeAndAggregateId = postgresAggregateRootLoader.getByApplicationNamingAndAggregateRootTypeAndAggregateId(
                givenFromApplication, givenAggregateRootType, givenAggregateId);

        // Then
        final ObjectNode expectedAggregateRootPayload = objectMapper.createObjectNode();
        expectedAggregateRootPayload.put("id", TodoId.USER_1_TODO_1.id());
        expectedAggregateRootPayload.put("description", "lorem ipsum");
        expectedAggregateRootPayload.put("status", "DONE");
        expectedAggregateRootPayload.put("important", false);
        assertThat(byAggregateRootTypeAndAggregateId).isEqualTo(
                new AggregateRootLoaded<>(
                        AggregateRootType.from(TodoAggregateRoot.class),
                        new AnyAggregateId(TodoId.USER_1_TODO_1.id()),
                        new LastAggregateVersion(1),
                        encrypted,
                        DecryptablePayload.ofDecrypted(expectedAggregateRootPayload),
                        TodoAggregateRoot.OWNED_BY_USER_1,
                        TodoAggregateRoot.BELONGS_TO_USER_1));
    }
}
