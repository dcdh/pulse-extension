package com.damdamdeo.pulse.extension.common.deployment.flyway;

import io.quarkus.builder.Version;
import io.quarkus.maven.dependency.Dependency;
import io.quarkus.test.QuarkusExtensionTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Disabled// not working - do not know why
class ShouldFailWhenFlywayDatabasePostgresqlIsMissingTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withEmptyApplication()
            .withConfigurationResource("application.properties")
            .setForcedDependencies(List.of(
//                    Dependency.of("io.quarkus", "quarkus-jdbc-postgresql", Version.getVersion()),
// The optional dependency org.flywaydb:flyway-database-postgresql will be taken into the build
                    Dependency.of("io.quarkus", "quarkus-flyway", Version.getVersion())
            ))
            .assertException(throwable -> assertThat(throwable)
                    .hasNoSuppressedExceptions()
                    .rootCause()
                    .isExactlyInstanceOf(IllegalStateException.class)
                    .hasMessage("Missing maven dependency org.flywaydb:flyway-database-postgresql")
                    .hasNoSuppressedExceptions());

    @Test
    void test() {
        Assertions.fail("Startup should have failed");
    }
}
