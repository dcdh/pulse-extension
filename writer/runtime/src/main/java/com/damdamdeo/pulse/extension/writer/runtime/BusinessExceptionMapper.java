package com.damdamdeo.pulse.extension.writer.runtime;

import com.damdamdeo.pulse.extension.core.BusinessException;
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

import java.util.Objects;

@Provider
@Priority(Priorities.USER)
@APIResponse(responseCode = "409", description = "BusinessException")
public class BusinessExceptionMapper extends ExceptionMapperBase<BusinessException>
        implements ExceptionMapper<BusinessException> {

    private final Instance<BusinessExceptionToHttpProblemDetailMapper> businessExceptionToHttpProblemDetailMapperInstance;

    public BusinessExceptionMapper(final PostProcessorsRegistry postProcessorsRegistry,
                                   final Instance<BusinessExceptionToHttpProblemDetailMapper> businessExceptionToHttpProblemDetailMapperInstance) {
        super(postProcessorsRegistry);
        this.businessExceptionToHttpProblemDetailMapperInstance = Objects.requireNonNull(businessExceptionToHttpProblemDetailMapperInstance);
    }

    @Override
    protected HttpProblem toProblem(final BusinessException exception) {
        final Response.Status status = Response.Status.CONFLICT;
        if (businessExceptionToHttpProblemDetailMapperInstance.isResolvable()) {
            return HttpProblem.valueOf(status, businessExceptionToHttpProblemDetailMapperInstance.get().toDetail(exception));
        } else {
            return HttpProblem.valueOf(status);
        }
    }
}
