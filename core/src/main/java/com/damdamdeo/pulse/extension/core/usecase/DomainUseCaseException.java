package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.UnauthorizedException;

import java.util.Objects;

public final class DomainUseCaseException extends Exception {

    private final DomainUseCaseExceptionCode domainUseCaseExceptionCode;

    public DomainUseCaseException(final UnauthorizedException exception) {
        this(exception, DomainUseCaseExceptionCode.FORBIDDEN);
    }

    public DomainUseCaseException(final Throwable cause, final DomainUseCaseExceptionCode domainUseCaseExceptionCode) {
        super(cause);
        this.domainUseCaseExceptionCode = Objects.requireNonNull(domainUseCaseExceptionCode);
    }

    public DomainUseCaseExceptionCode domainUseCaseExceptionCode() {
        return domainUseCaseExceptionCode;
    }

    public boolean isForbidden() {
        return domainUseCaseExceptionCode == DomainUseCaseExceptionCode.FORBIDDEN;
    }

    public boolean isBusinessFailure() {
        return domainUseCaseExceptionCode == DomainUseCaseExceptionCode.BUSINESS_FAILURE;
    }

    public boolean isInfrastructureFailure() {
        return domainUseCaseExceptionCode == DomainUseCaseExceptionCode.INFRASTRUCTURE_FAILURE;
    }
}
