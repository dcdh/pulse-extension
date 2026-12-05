package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import io.quarkus.builder.Version;
import io.quarkus.logging.Log;
import io.quarkus.maven.dependency.Dependency;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.ConfigProvider;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class PostgresFlywayTest extends AbstractWriterTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class)
                    .addClasses(
                            StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class)
                    .addAsResource("V1__init.sql", "/db/migration/V1__init.sql"))
            // disable compose dev service and use a new instance of postgres to ensure that flyway will be tested
            // compose dev service comes with initialization scripts we do not want them here
            .overrideConfigKey("quarkus.compose.devservices.enabled", "false")
            .overrideConfigKey("quarkus.datasource.devservices.enabled", "true")
            .overrideConfigKey("quarkus.log.category.\"io.quarkus.flyway.runtime\".min-level", "DEBUG")
            .overrideConfigKey("quarkus.log.category.\"io.quarkus.flyway.runtime\".level", "DEBUG")
            .withConfigurationResource("application.properties")
            .setForcedDependencies(List.of(
                    Dependency.of("io.quarkus", "quarkus-flyway", Version.getVersion()),
                    Dependency.of("org.flywaydb", "flyway-database-postgresql", "11.12.0")
            ));

    @Inject
    DataSource dataSource;

    @Test
    void shouldGenerateFlywayConfiguration() {
        assertAll(
                () -> assertThat(ConfigProvider.getConfig().getValue("quarkus.flyway.migrate-at-start", Boolean.class))
                        .isTrue(),
                () -> assertThat(ConfigProvider.getConfig().getValue("quarkus.flyway.baseline-on-migrate", Boolean.class))
                        .isTrue()
        );
    }

    @Test
    void shouldTablesBeInitialized() {
        // Given

        // When

        final List<String> tables = new ArrayList<>();
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(
                     // language=sql
                     """
                                 SELECT table_schema, table_name
                                 FROM information_schema.tables
                                 ORDER BY table_schema, table_name
                             """);
             final ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                final String schema = rs.getString("table_schema");
                final String table = rs.getString("table_name");
                tables.add(schema + "." + table);
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }

        // Then
        assertThat(tables).contains("todo_taking.flyway_schema_history",
                "todo_taking.sample_table");
    }

    @Test
    void shouldHaveInitializeFlywaySchemaHistoryWithPulseInitializationScript() {
        // Given
        boolean found = false;

        // When
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement ps = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT version, description, script, installed_by, success
                             FROM todo_taking.flyway_schema_history
                             ORDER BY installed_rank
                             """
             );
             final ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                final String version = rs.getString("version");
                final String description = rs.getString("description");
                final String script = rs.getString("script");
                final String installedBy = rs.getString("installed_by");
                final boolean success = rs.getBoolean("success");

                Log.infov("version ''{0}'' - description ''{1}'' - script ''{2}'' - installed_by ''{3}'' - success ''{4}''",
                        version, description, script, installedBy, success);

                if ("init".equalsIgnoreCase(description) && success) {
                    found = true;
                }
            }
        } catch (final SQLException e) {
            throw new RuntimeException(e);
        }

        // Then
        assertThat(found)
                .as("Flyway schema history should contain Pulse initialization migration V0")
                .isTrue();
    }
}
