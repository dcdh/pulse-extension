package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.BusinessException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseExceptionCode;
import com.damdamdeo.pulse.extension.writer.deployment.writeusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.writeusecase.StubExecutedByResolver;
import com.damdamdeo.pulse.extension.writer.runtime.BusinessExceptionToHttpProblemDetailMapper;
import io.quarkus.test.QuarkusExtensionTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

class WriteUseCaseExceptionMapperTest extends AbstractWriterTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class))
            .withConfigurationResource("application.properties");

    @ApplicationScoped
    public static final class DefaultBusinessExceptionToHttpProblemDetailMapper implements BusinessExceptionToHttpProblemDetailMapper {

        @Override
        public String toDetail(final BusinessException exception) {
            return switch (exception.getCause()) {
                case MyException e -> "MyException with context detail";
                default -> "BusinessException with context detail";
            };
        }
    }

    @Path("/writeUseCaseException")
    public static class WriteUseCaseExceptionResource {

        @GET
        @Produces(MediaType.TEXT_PLAIN)
        @Path("businessException")
        public String businessException() throws WriteUseCaseException {
            throw new WriteUseCaseException(new BusinessException(new RuntimeException()), WriteUseCaseExceptionCode.BUSINESS_FAILURE);
        }

        @GET
        @Produces(MediaType.TEXT_PLAIN)
        @Path("businessException/myException")
        public String businessExceptionMyException() throws WriteUseCaseException {
            throw new WriteUseCaseException(new BusinessException(new MyException()), WriteUseCaseExceptionCode.BUSINESS_FAILURE);
        }

        @GET
        @Produces(MediaType.TEXT_PLAIN)
        @Path("forbidden")
        public String forbidden() throws WriteUseCaseException {
            throw new WriteUseCaseException(new RuntimeException(), WriteUseCaseExceptionCode.FORBIDDEN);
        }

        @GET
        @Produces(MediaType.TEXT_PLAIN)
        @Path("infrastructureFailure")
        public String infrastructureFailure() throws WriteUseCaseException {
            throw new WriteUseCaseException(new RuntimeException(), WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }

        @GET
        @Produces(MediaType.TEXT_PLAIN)
        @Path("unknown")
        public String unknown() throws WriteUseCaseException {
            throw new WriteUseCaseException(new RuntimeException(), WriteUseCaseExceptionCode.UNKNOWN);
        }
    }

    public static final class MyException extends RuntimeException {

    }

    @Test
    void shouldDefineOpenApiException() {
        final String httpProblemRef = "#/components/schemas/HttpProblem";

        final ValidatableResponse openApi = given()
                .accept(ContentType.JSON)
                .get("/q/openapi")
                .then()
                .statusCode(200)
                .body("openapi", equalTo("3.1.0"))
                .body("components.schemas.HttpProblem.type", equalTo("object"));

        openApi
                .rootPath("paths['/writeUseCaseException/businessException'].get")
                .body("summary", equalTo("Business Exception"))
                .body("tags", equalTo(List.of("Write Use Case Exception Resource")))
                .body("responses['200'].description", equalTo("OK"))
                .body("responses['200'].content['text/plain'].schema.type", equalTo("string"))
                .body("responses['409'].description", equalTo("Conflict"))
                .body("responses['409'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef))
                .body("responses['500'].description", equalTo("Something wrong happened !"))
                .body("responses['500'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef));

        openApi
                .rootPath("paths['/writeUseCaseException/businessException/myException'].get")
                .body("summary", equalTo("Business Exception My Exception"))
                .body("tags", equalTo(List.of("Write Use Case Exception Resource")))
                .body("responses['200'].description", equalTo("OK"))
                .body("responses['200'].content['text/plain'].schema.type", equalTo("string"))
                .body("responses['409'].description", equalTo("Conflict"))
                .body("responses['409'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef))
                .body("responses['500'].description", equalTo("Something wrong happened !"))
                .body("responses['500'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef));

        openApi
                .rootPath("paths['/writeUseCaseException/forbidden'].get")
                .body("summary", equalTo("Forbidden"))
                .body("tags", equalTo(List.of("Write Use Case Exception Resource")))
                .body("responses['200'].description", equalTo("OK"))
                .body("responses['200'].content['text/plain'].schema.type", equalTo("string"))
                .body("responses['409'].description", equalTo("Conflict"))
                .body("responses['409'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef))
                .body("responses['500'].description", equalTo("Something wrong happened !"))
                .body("responses['500'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef));

        openApi
                .rootPath("paths['/writeUseCaseException/infrastructureFailure'].get")
                .body("summary", equalTo("Infrastructure Failure"))
                .body("tags", equalTo(List.of("Write Use Case Exception Resource")))
                .body("responses['200'].description", equalTo("OK"))
                .body("responses['200'].content['text/plain'].schema.type", equalTo("string"))
                .body("responses['409'].description", equalTo("Conflict"))
                .body("responses['409'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef))
                .body("responses['500'].description", equalTo("Something wrong happened !"))
                .body("responses['500'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef));

        openApi
                .rootPath("paths['/writeUseCaseException/unknown'].get")
                .body("summary", equalTo("Unknown"))
                .body("tags", equalTo(List.of("Write Use Case Exception Resource")))
                .body("responses['200'].description", equalTo("OK"))
                .body("responses['200'].content['text/plain'].schema.type", equalTo("string"))
                .body("responses['409'].description", equalTo("Conflict"))
                .body("responses['409'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef))
                .body("responses['500'].description", equalTo("Something wrong happened !"))
                .body("responses['500'].content['application/problem+json'].schema.$ref", equalTo(httpProblemRef));
    }

    @Test
    void shouldReturnExpectedResponseOnBusinessException() {
        given()
                .when().get("/writeUseCaseException/businessException")
                .then().statusCode(400)
                .body("status", is(400))
                .body("title", is("Bad Request"))
                .body("detail", is("BusinessException with context detail"))
                .body("instance", is("/writeUseCaseException/businessException"));
    }

    @Test
    void shouldReturnExpectedResponseOnCustomBusinessException() {
        given()
                .when().get("/writeUseCaseException/businessException/myException")
                .then().statusCode(400)
                .body("status", is(400))
                .body("title", is("Bad Request"))
                .body("detail", is("MyException with context detail"))
                .body("instance", is("/writeUseCaseException/businessException/myException"));
    }

    @Test
    void shouldReturnExpectedResponseOnForbidden() {
        given()
                .when().get("/writeUseCaseException/forbidden")
                .then().statusCode(403)
                .body("status", is(403))
                .body("title", is("Forbidden"))
                .body("detail", nullValue())
                .body("instance", is("/writeUseCaseException/forbidden"));
    }

    @Test
    void shouldReturnExpectedResponseOnInfrastructureFailure() {
        given()
                .when().get("/writeUseCaseException/infrastructureFailure")
                .then().statusCode(500)
                .body("status", is(500))
                .body("title", is("Internal Server Error"))
                .body("detail", nullValue())
                .body("instance", is("/writeUseCaseException/infrastructureFailure"));
    }

    @Test
    void shouldReturnExpectedResponseOnUnknown() {
        given()
                .when().get("/writeUseCaseException/unknown")
                .then().statusCode(404)
                .body("status", is(404))
                .body("title", is("Not Found"))
                .body("detail", nullValue())
                .body("instance", is("/writeUseCaseException/unknown"));
    }
}
