package com.damdamdeo.pulse.extension.writer.runtime;

import com.damdamdeo.pulse.extension.core.BusinessException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import io.quarkiverse.httpproblem.ExceptionMapperBase;
import io.quarkiverse.httpproblem.HttpProblem;
import io.quarkiverse.httpproblem.postprocessing.PostProcessorsRegistry;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Instance;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import java.util.Objects;

@Provider
@Priority(Priorities.USER)
@APIResponses({
        @APIResponse(responseCode = "409", description = "Conflict"),
        @APIResponse(responseCode = "500", description = "Something wrong happened !")
})
public class WriteUseCaseExceptionMapper extends ExceptionMapperBase<WriteUseCaseException>
        implements ExceptionMapper<WriteUseCaseException> {

    private final Instance<BusinessExceptionToHttpProblemDetailMapper> businessExceptionToHttpProblemDetailMapperInstance;

    public WriteUseCaseExceptionMapper(final PostProcessorsRegistry postProcessorsRegistry,
                                        final Instance<BusinessExceptionToHttpProblemDetailMapper> businessExceptionToHttpProblemDetailMapperInstance) {
        super(postProcessorsRegistry);
        this.businessExceptionToHttpProblemDetailMapperInstance = Objects.requireNonNull(businessExceptionToHttpProblemDetailMapperInstance);
    }

    @Override
    protected HttpProblem toProblem(final WriteUseCaseException exception) {
        Objects.requireNonNull(exception);
        final Response.Status status = switch (exception.writeUseCaseExceptionCode()) {
            case UNKNOWN -> Response.Status.NOT_FOUND;
            case FORBIDDEN -> Response.Status.FORBIDDEN;
            case BUSINESS_FAILURE -> Response.Status.BAD_REQUEST;
            case INFRASTRUCTURE_FAILURE -> Response.Status.INTERNAL_SERVER_ERROR;
        };
        if (exception.isBusinessFailure()) {
            for (Throwable cause = exception.getCause(); cause != null; cause = cause.getCause()) {
                if (cause instanceof BusinessException business) {
                    if (businessExceptionToHttpProblemDetailMapperInstance.isResolvable()) {
                        return HttpProblem.valueOf(status, businessExceptionToHttpProblemDetailMapperInstance.get()
                                .toDetail(business));
                    }
                }
            }
        }
        return HttpProblem.valueOf(status);
    }
}
