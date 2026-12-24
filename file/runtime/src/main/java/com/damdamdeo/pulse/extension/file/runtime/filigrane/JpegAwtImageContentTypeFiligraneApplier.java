package com.damdamdeo.pulse.extension.file.runtime.filigrane;

import com.damdamdeo.pulse.extension.core.query.file.ContentType;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@Unremovable
public class JpegAwtImageContentTypeFiligraneApplier extends AwtImageContentTypeFiligraneApplier {

    @Override
    public ContentType contentType() {
        return ContentType.IMAGE_JPEG;
    }
}
