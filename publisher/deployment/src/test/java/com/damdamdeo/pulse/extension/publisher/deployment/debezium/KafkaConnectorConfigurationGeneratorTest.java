package com.damdamdeo.pulse.extension.publisher.deployment.debezium;

import com.damdamdeo.pulse.extension.publisher.runtime.debezium.DebeziumConfigurator;
import com.damdamdeo.pulse.extension.publisher.runtime.debezium.KafkaConnectorConfigurationDTO;
import com.damdamdeo.pulse.extension.publisher.runtime.debezium.KafkaConnectorConfigurationGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.QuarkusExtensionTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import java.util.regex.Matcher;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertAll;

class KafkaConnectorConfigurationGeneratorTest extends AbstractPublisherTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withConfigurationResource("application.properties")
            .overrideConfigKey("quarkus.arc.exclude-types",
                    "com.damdamdeo.pulse.extension.core.usecase.GuardDomainUseCaseTest$StubDomainUseCase,"
                            + DebeziumConfigurator.class.getName())
            .overrideConfigKey("pulse.debezium.topic-creation.default-partitions", "2");

    @Inject
    KafkaConnectorConfigurationGenerator kafkaConnectorConfigurationGenerator;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @ConfigProperty(name = "pulse.debezium.connect.port")
    int pulseDebeziumConnectPort;

    @Test
    void shouldExtractPostgresUrlParameters() {
        // Given
        final String givenJdbcPostgresUrl = "jdbc:postgresql://localhost:34879/quarkus";

        // When
        final Matcher matcher = KafkaConnectorConfigurationGenerator.JDBC_POSTGRES_PATTERN.matcher(givenJdbcPostgresUrl);

        // Then
        assertAll(
                () -> assertThat(matcher.matches()).isTrue(),
                () -> assertThat(matcher.group("host")).isEqualTo("localhost"),
                () -> assertThat(matcher.group("port")).isEqualTo("34879"),
                () -> assertThat(matcher.group("database")).isEqualTo("quarkus")
        );
    }

    /**
     * WARNING order of transformation is fundamental
     * To make the partitioner works it must be defined before all transformation likes unwrap and filterFields.
     * unwrap will remove before, after, op ... and the partitioner needs them to work.
     * Without them this log will be displayed "Skipping tombstone or message without envelope" and partitioner will stop here.
     */
    @Test
    void shouldGenerateKafkaConnectorConfiguration() throws JsonProcessingException, JSONException {
        // Given

        // When
        final KafkaConnectorConfigurationDTO kafkaConnectorConfigurationDTO = kafkaConnectorConfigurationGenerator.generateConnectorConfiguration();

        // Then
        final String jsonConfiguration = objectMapper.writeValueAsString(kafkaConnectorConfigurationDTO);
        JSONAssert.assertEquals(
                // language=json
                """
                        {
                          "name": "todo_taking",
                          "config": {
                            "name": "todo_taking",
                            "schema": "todo_taking",
                            "database.hostname": "postgres",
                            "database.port": "5432",
                            "database.user": "quarkus",
                            "database.password": "quarkus",
                            "database.dbname": "quarkus",
                            "key.converter": "org.apache.kafka.connect.json.JsonConverter",
                            "value.converter": "org.apache.kafka.connect.json.JsonConverter",
                            "key.converter.schemas.enable": "false",
                            "value.converter.schemas.enable": "false",
                            "topic.prefix": "pulse",
                            "plugin.name": "pgoutput",
                            "publish.via.partition.root": "true",
                            "transforms": "partitioner,unwrap,filterFields",
                            "transforms.unwrap.type": "io.debezium.transforms.ExtractNewRecordState",
                            "transforms.unwrap.drop.tombstones": "false",
                            "transforms.unwrap.delete.handling.mode": "drop",
                            "transforms.unwrap.operation.header": "true",
                            "transforms.unwrap.add.headers": "source.version,source.connector,source.name,source.ts_ms,source.db,source.schema,source.table,source.txId,source.lsn",
                            "transforms.filterFields.type": "org.apache.kafka.connect.transforms.ReplaceField$Value",
                            "transforms.filterFields.include": "stored_at,event_type,event_payload,owned_by,belongs_to,executed_by,last_version,aggregate_root_payload",
                            "transforms.partitioner.type": "io.debezium.transforms.partitions.PartitionRouting",
                            "transforms.partitioner.partition.payload.fields": "change.belongs_to",
                            "transforms.partitioner.partition.topic.num": 2,
                            "transforms.partitioner.partition.hash.function": "java",
                            "connector.class": "io.debezium.connector.postgresql.PostgresConnector",
                            "schema.include.list": "todo_taking",
                            "table.include.list": "todo_taking.event,todo_taking.aggregate_root",
                            "tombstones.on.delete": "false",
                            "compression.type": "lz4",
                            "topic.creation.default.replication.factor": 1,
                            "topic.creation.default.partitions": 2,
                            "topic.creation.default.cleanup.policy": "compact",
                            "topic.creation.default.compression.type": "lz4",
                            "publication.name": "todo_taking_publication",
                            "publication.autocreate.mode": "all_tables",
                            "slot.name": "todo_taking_slot",
                            "slot.drop.on.stop": "false"
                          }
                        }
                        """, jsonConfiguration, JSONCompareMode.STRICT);
    }

    @Test
    void shouldGeneratedKafkaConnectorConfigurationBeValid() throws JsonProcessingException {
// https://docs.confluent.io/platform/current/connect/references/restapi.html#put--connector-plugins-(string-name)-config-validate
        // Given
        final KafkaConnectorConfigurationDTO kafkaConnectorConfigurationDTO = kafkaConnectorConfigurationGenerator.generateConnectorConfiguration();
        final String jsonConfiguration = objectMapper.writeValueAsString(kafkaConnectorConfigurationDTO.config());// must takes config part

        // When && Then
        given()
                .baseUri("http://localhost:%d".formatted(pulseDebeziumConnectPort))
                .contentType(ContentType.JSON)
                .body(jsonConfiguration)
                .log().all()
                .when()
                .put("/connector-plugins/io.debezium.connector.postgresql.PostgresConnector/config/validate")
                .then()
                .log().all()
                .statusCode(200)
                .body("error_count", is(0));
    }
}
