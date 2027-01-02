package com.damdamdeo.pulse.extension.file.deployment;

import com.damdamdeo.pulse.extension.core.query.file.*;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;

public class IndexProcessor {

    @BuildStep
    AdditionalIndexedClassesBuildItem addToIndex() {
        return new AdditionalIndexedClassesBuildItem(Filename.class.getName(),
                FileIdentifier.class.getName(),
                ContentLength.class.getName(),
                UploadedAt.class.getName(),
                UploadedBy.class.getName(),
                FileMetadata.class.getName(),
                CustomMetadata.class.getName(),
                EncryptedCustomMetadata.class.getName(),
                EncryptedFileInfo.class.getName(),
                EncryptedFileMetadata.class.getName(),
                EncryptedUploadedBy.class.getName());
    }
}
