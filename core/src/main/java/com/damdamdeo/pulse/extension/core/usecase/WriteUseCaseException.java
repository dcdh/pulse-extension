package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.UnauthorizedException;

import java.util.Objects;

public final class WriteUseCaseException extends Exception {

    private final WriteUseCaseExceptionCode writeUseCaseExceptionCode;

    public WriteUseCaseException(final UnauthorizedException exception) {
        this(exception, WriteUseCaseExceptionCode.FORBIDDEN);
    }

    public WriteUseCaseException(final Throwable cause, final WriteUseCaseExceptionCode writeUseCaseExceptionCode) {
        super(cause);
        this.writeUseCaseExceptionCode = Objects.requireNonNull(writeUseCaseExceptionCode);
    }

    public WriteUseCaseExceptionCode writeUseCaseExceptionCode() {
        return writeUseCaseExceptionCode;
    }

    public boolean isForbidden() {
        return writeUseCaseExceptionCode == WriteUseCaseExceptionCode.FORBIDDEN;
    }

    public boolean isBusinessFailure() {
        return writeUseCaseExceptionCode == WriteUseCaseExceptionCode.BUSINESS_FAILURE;
    }

    public boolean isInfrastructureFailure() {
        return writeUseCaseExceptionCode == WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
    }
}
