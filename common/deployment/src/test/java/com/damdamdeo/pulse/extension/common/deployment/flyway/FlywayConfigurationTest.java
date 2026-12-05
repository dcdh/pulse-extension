package com.damdamdeo.pulse.extension.common.deployment.flyway;

import com.damdamdeo.pulse.extension.common.deployment.StubPassphraseRepository;
import io.quarkus.builder.Version;
import io.quarkus.maven.dependency.Dependency;
import io.quarkus.test.QuarkusExtensionTest;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class FlywayConfigurationTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(javaArchive -> javaArchive.addClass(StubPassphraseRepository.class))
            .withConfigurationResource("application.properties")
            .setForcedDependencies(List.of(
                    Dependency.of("io.quarkus", "quarkus-jdbc-postgresql", Version.getVersion()),
                    Dependency.of("io.quarkus", "quarkus-flyway", Version.getVersion()),
                    Dependency.of("org.flywaydb", "flyway-database-postgresql", "11.12.0")
            ));


    @Test
    void shouldGenerateFlywayConfiguration() {
        assertAll(
                () -> assertThat(ConfigProvider.getConfig().getValue("quarkus.flyway.migrate-at-start", Boolean.class))
                        .isTrue(),
                () -> assertThat(ConfigProvider.getConfig().getValue("quarkus.flyway.baseline-on-migrate", Boolean.class))
                        .isTrue()
        );
    }
}
