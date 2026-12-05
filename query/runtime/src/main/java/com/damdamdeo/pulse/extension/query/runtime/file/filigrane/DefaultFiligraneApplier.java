package com.damdamdeo.pulse.extension.query.runtime.file.filigrane;

import com.damdamdeo.pulse.extension.core.query.file.FileContent;
import com.damdamdeo.pulse.extension.core.query.file.UnsupportedContentTypeException;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.FiligraneApplier;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.UnableToApplyFiligraneException;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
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
    private final PulseQueryConfig pulseQueryConfig;

    public DefaultFiligraneApplier(@All final List<ContentTypeFiligraneApplier> contentTypeFiligraneAppliers,
                                   final PulseQueryConfig pulseQueryConfig) {
        this.contentTypeFiligraneAppliers = Objects.requireNonNull(contentTypeFiligraneAppliers);
        this.pulseQueryConfig = Objects.requireNonNull(pulseQueryConfig);
    }

    @Override
    public FileContent apply(final FileContent fileContent) throws UnableToApplyFiligraneException {
        Objects.requireNonNull(fileContent);
        if (pulseQueryConfig.file().filigrane().isEmpty()) {
            LOGGER.fine("Filigrane not defined - none applied");
            return fileContent;
        }

        for (final ContentTypeFiligraneApplier applier : contentTypeFiligraneAppliers) {
            if (fileContent.contentType().equals(applier.contentType())) {
                return applier.apply(fileContent, pulseQueryConfig.file().filigrane().get());
            }
        }
        throw new UnableToApplyFiligraneException(new UnsupportedContentTypeException());
    }
}
