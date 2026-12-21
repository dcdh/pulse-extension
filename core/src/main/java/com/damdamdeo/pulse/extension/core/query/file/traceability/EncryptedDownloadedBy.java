package com.damdamdeo.pulse.extension.core.query.file.traceability;

import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;

import java.util.Objects;

public record EncryptedDownloadedBy(ExecutedByEncoded executedByEncoded) {

    public EncryptedDownloadedBy {
        Objects.requireNonNull(executedByEncoded);
    }
}
