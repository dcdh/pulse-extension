package com.damdamdeo.pulse.extension.core.executedby;

import com.damdamdeo.pulse.extension.core.encryption.DecryptionException;

public class UnableToDecodeException extends Exception {

    public UnableToDecodeException(final Throwable cause) {
        super(cause);
    }

    public boolean isBanned() {
        return getCause() instanceof DecryptionException && ((DecryptionException) getCause()).isBanned();
    }
}
