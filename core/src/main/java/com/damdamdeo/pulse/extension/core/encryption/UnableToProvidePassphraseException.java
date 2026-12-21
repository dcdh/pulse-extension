package com.damdamdeo.pulse.extension.core.encryption;

public class UnableToProvidePassphraseException extends Exception {

    public UnableToProvidePassphraseException(final Throwable cause) {
        super(cause);
    }

    public boolean isBanned() {
        return getCause() instanceof PassphraseBannedException;
    }
}
