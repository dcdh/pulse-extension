package com.damdamdeo.pulse.extension.query.deployment.file.filigrane;

import com.damdamdeo.pulse.extension.core.query.file.ContentType;
import com.damdamdeo.pulse.extension.core.query.file.FileContent;
import com.damdamdeo.pulse.extension.core.query.file.FileIdentifier;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.UnableToApplyFiligraneException;
import com.damdamdeo.pulse.extension.query.deployment.file.Resource;
import com.damdamdeo.pulse.extension.query.deployment.file.TestResourceProvider;
import com.damdamdeo.pulse.extension.query.runtime.file.filigrane.DefaultFiligraneApplier;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class DefaultUndefinedFiligraneApplierTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot((jar) -> jar.addClasses(FiligraneTestSpy.class,
                            TestResourceProvider.class, Resource.class)
                    .addAsResource("facture.jpeg")
                    .addAsResource("facture.jpg")
                    .addAsResource("facture.pdf")
                    .addAsResource("facture.png"))
            .withConfigurationResource("application.properties");

    @ConfigProperty(name = "pulse.query.file.filigrane")
    Optional<String> filigrane;

    @Inject
    DefaultFiligraneApplier defaultFiligraneApplier;

    @Inject
    FiligraneTestSpy filigraneTestSpy;

    @Test
    void shouldNotApplyWhenFiligraneIsNotDefined() {
        // Given
        try {
            final Resource resource = TestResourceProvider.getResourceFromStream("/facture.jpeg");
            final FileContent fileContent = new FileContent(new FileIdentifier("facture.jpeg"), ContentType.IMAGE_JPEG, resource.contentLength(), resource.payload());

            // When
            final FileContent applied = defaultFiligraneApplier.apply(fileContent);

            // Then
            assertAll(
                    () -> assertThat(filigrane).isEmpty(),
                    () -> assertThat(applied.id()).isEqualTo(new FileIdentifier("facture.jpeg")),
                    () -> assertThat(applied.contentType()).isEqualTo(ContentType.IMAGE_JPEG),
                    () -> assertThat(applied.contentLength().contentLength()).isGreaterThan(1L),
                    () -> assertThat(filigraneTestSpy.getCalled()).isEmpty()
            );
        } catch (final UnableToApplyFiligraneException exception) {
            throw new RuntimeException(exception);
        }
    }
}
