package com.damdamdeo.pulse.extension.core.usecase;

import java.util.Objects;

public final class UseCaseExecutionException extends Exception {

    private final DomainUseCaseExceptionCode useCaseExceptionCode;

    public UseCaseExecutionException(final Throwable cause, final DomainUseCaseExceptionCode useCaseExceptionCode) {
        super(cause);
        this.useCaseExceptionCode = Objects.requireNonNull(useCaseExceptionCode);
    }

    public DomainUseCaseExceptionCode useCaseExceptionCode() {
        return useCaseExceptionCode;
    }
}
