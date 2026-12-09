package com.damdamdeo.pulse.extension.query.runtime;

import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import io.quarkiverse.httpproblem.ExceptionMapperBase;
import io.quarkiverse.httpproblem.HttpProblem;
import io.quarkiverse.httpproblem.postprocessing.PostProcessorsRegistry;
import io.quarkus.logging.Log;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import java.util.stream.Collectors;

@Provider
@Priority(Priorities.USER)
@APIResponses({
        @APIResponse(responseCode = "404", description = "Not found"),
        @APIResponse(responseCode = "403", description = "Forbidden access"),
        @APIResponse(responseCode = "409", description = "Conflict"),
        @APIResponse(responseCode = "400", description = "Bad Request"),
        @APIResponse(responseCode = "500", description = "Something wrong happened !")
})
public class QueryUseCaseExceptionMapper extends ExceptionMapperBase<QueryUseCaseException> implements ExceptionMapper<QueryUseCaseException> {

    public QueryUseCaseExceptionMapper(final PostProcessorsRegistry postProcessorsRegistry) {
        super(postProcessorsRegistry);
    }

    @Override
    protected HttpProblem toProblem(final QueryUseCaseException exception) {
        final Response.Status status = switch (exception.queryUseCaseExceptionCode()) {
            case UNKNOWN -> Response.Status.NOT_FOUND;
            case FORBIDDEN -> Response.Status.FORBIDDEN;
            case CONFLICT -> Response.Status.CONFLICT;
            case FAIL_FAST_CONDITION_NOT_MET -> Response.Status.BAD_REQUEST;
            case INFRASTRUCTURE_FAILURE -> Response.Status.INTERNAL_SERVER_ERROR;
        };
        final String details = ExceptionUtils.getThrowableList(exception).stream()
                .map(Throwable::toString)
                .collect(Collectors.joining(" -> "));
        Log.error(details);
        return HttpProblem.valueOf(status, exception.getMessage());
    }
}
