package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.UnauthorizedException;

import java.util.Objects;

public class QueryUseCaseException extends Exception {

    private final QueryUseCaseExceptionCode queryUseCaseExceptionCode;

    public QueryUseCaseException(final UnauthorizedException exception) {
        this(exception, QueryUseCaseExceptionCode.FORBIDDEN);
    }

    public QueryUseCaseException(final Throwable cause, final QueryUseCaseExceptionCode queryUseCaseExceptionCode) {
        super(cause);
        this.queryUseCaseExceptionCode = Objects.requireNonNull(queryUseCaseExceptionCode);
    }

    public QueryUseCaseExceptionCode queryUseCaseExceptionCode() {
        return queryUseCaseExceptionCode;
    }
}
