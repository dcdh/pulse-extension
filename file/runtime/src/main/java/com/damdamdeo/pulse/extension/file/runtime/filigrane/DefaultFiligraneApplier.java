package com.damdamdeo.pulse.extension.file.runtime.filigrane;

import com.damdamdeo.pulse.extension.core.query.file.FileContent;
import com.damdamdeo.pulse.extension.core.query.file.UnsupportedContentTypeException;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.FiligraneApplier;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.UnableToApplyFiligraneException;
import com.damdamdeo.pulse.extension.file.runtime.PulseFileConfig;
import io.quarkus.arc.All;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

@ApplicationScoped
@Unremovable
public class DefaultFiligraneApplier implements FiligraneApplier {

    private static final Logger LOGGER = Logger.getLogger(DefaultFiligraneApplier.class.getName());

    private final List<ContentTypeFiligraneApplier> contentTypeFiligraneAppliers;
    private final PulseFileConfig pulseFileConfig;

    public DefaultFiligraneApplier(@All final List<ContentTypeFiligraneApplier> contentTypeFiligraneAppliers,
                                   final PulseFileConfig pulseFileConfig) {
        this.contentTypeFiligraneAppliers = Objects.requireNonNull(contentTypeFiligraneAppliers);
        this.pulseFileConfig = Objects.requireNonNull(pulseFileConfig);
    }

    @Override
    public FileContent apply(final FileContent fileContent) throws UnableToApplyFiligraneException {
        Objects.requireNonNull(fileContent);
        if (pulseFileConfig.filigrane().isEmpty()) {
            LOGGER.fine("Filigrane not defined - none applied");
            return fileContent;
        }

        for (final ContentTypeFiligraneApplier applier : contentTypeFiligraneAppliers) {
            if (fileContent.contentType().equals(applier.contentType())) {
                return applier.apply(fileContent, pulseFileConfig.filigrane().get());
            }
        }
        throw new UnableToApplyFiligraneException(new UnsupportedContentTypeException());
    }
}
