package com.damdamdeo.pulse.extension.core.usecase;

import java.util.Objects;

public final class UseCaseExecutionException extends Exception {

    private final WriteUseCaseExceptionCode useCaseExceptionCode;

    public UseCaseExecutionException(final Throwable cause, final WriteUseCaseExceptionCode useCaseExceptionCode) {
        super(cause);
        this.useCaseExceptionCode = Objects.requireNonNull(useCaseExceptionCode);
    }

    public WriteUseCaseExceptionCode useCaseExceptionCode() {
        return useCaseExceptionCode;
    }
}
