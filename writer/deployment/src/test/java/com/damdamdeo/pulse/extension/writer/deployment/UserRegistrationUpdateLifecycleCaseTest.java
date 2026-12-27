package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.User;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.UserView;
import com.damdamdeo.pulse.extension.core.command.RegisterUser;
import com.damdamdeo.pulse.extension.core.command.UserUpdateUsername;
import com.damdamdeo.pulse.extension.core.connecteduser.registration.UserRegistrationWriteUseCase;
import com.damdamdeo.pulse.extension.core.connecteduser.update.UserUpdateUserNameWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.writer.deployment.writeusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.writeusecase.StubExecutedByResolver;
import io.quarkus.builder.Version;
import io.quarkus.maven.dependency.Dependency;
import io.quarkus.test.QuarkusExtensionTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.util.List;
import java.util.Objects;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserRegistrationUpdateLifecycleCaseTest extends AbstractWriterTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardWriteUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class))
            .overrideConfigKey("quarkus.oidc.client-id", "account")
            .withConfigurationResource("application.properties")
            .setForcedDependencies(List.of(
                    Dependency.of("io.quarkus", "quarkus-oidc", Version.getVersion())
            ));

    @Inject
    DataSource dataSource;

    @Path("/user")
    public static class RegistrationEndpoint {

        @Inject
        UserRegistrationWriteUseCase userRegistrationWriteUseCase;

        @Inject
        UserUpdateUserNameWriteUseCase userUpdateUserNameWriteUseCase;

        @POST
        @Path("register")
        @Produces(MediaType.APPLICATION_JSON)
        public UserDTO register() throws WriteUseCaseException {
            final WriteResult<UserId, UserView> registered = userRegistrationWriteUseCase.execute(new RegisterUser());
            return UserDTO.from(registered.view());
        }

        @POST
        @Path("update")
        @Produces(MediaType.APPLICATION_JSON)
        public UserDTO update() throws WriteUseCaseException {
            final WriteResult<UserId, UserView> updated = userUpdateUserNameWriteUseCase.execute(new UserUpdateUsername(UserId.USER_1));
            return UserDTO.from(updated.view());
        }
    }

    public record UserDTO(String id, String username) {

        public UserDTO {
            Objects.requireNonNull(id);
            Objects.requireNonNull(username);
        }

        public static UserDTO from(final User user) {
            return new UserDTO(user.userId().id(), user.username().username());
        }
    }

    @Test
    @Order(1)
    void shouldRegisterUser() {
        // Given
        final String authServerUrl = ConfigProvider.getConfig().getValue("quarkus.oidc.auth-server-url", String.class);
        final String clientId = ConfigProvider.getConfig().getValue("quarkus.oidc.client-id", String.class);
        final String secret = ConfigProvider.getConfig().getValue("quarkus.oidc.credentials.secret", String.class);
        final String accessToken =
                given()
                        .contentType(ContentType.URLENC)
                        .formParam("grant_type", "password")
                        .formParam("client_id", clientId)
                        .formParam("client_secret", secret)
                        .formParam("username", "bob@mail.com")
                        .formParam("password", "bob")
                        .when()
                        .log().all()
                        .post("%s/protocol/openid-connect/token".formatted(authServerUrl))
                        .then()
                        .log().all()
                        .statusCode(200)
                        .extract()
                        .path("access_token");

        // When && Then
        given()
                .header("Authorization", "Bearer %s".formatted(accessToken))
                .when()
                .log().all()
                .post("/user/register")
                .then().log().all()
                .statusCode(200)
                .body("id", equalTo("U000001"))
                .body("username", equalTo("bob@mail.com"));
        assertThat(listEventsAggregateRootIdAggregateRootTypeEventType(dataSource)).containsExactly("U000001|UserAggregateRoot|UserRegistered");
    }

    // ok I only bob@gmail.com available - update should be allowed because other fields may have changed
    @Order(2)
    @Test
    void shouldUpdateUser() {
        // Given
        final String authServerUrl = ConfigProvider.getConfig().getValue("quarkus.oidc.auth-server-url", String.class);
        final String clientId = ConfigProvider.getConfig().getValue("quarkus.oidc.client-id", String.class);
        final String secret = ConfigProvider.getConfig().getValue("quarkus.oidc.credentials.secret", String.class);
        final String accessToken =
                given()
                        .contentType(ContentType.URLENC)
                        .formParam("grant_type", "password")
                        .formParam("client_id", clientId)
                        .formParam("client_secret", secret)
                        .formParam("username", "bob@mail.com")
                        .formParam("password", "bob")
                        .when()
                        .log().all()
                        .post("%s/protocol/openid-connect/token".formatted(authServerUrl))
                        .then()
                        .log().all()
                        .statusCode(200)
                        .extract()
                        .path("access_token");

        // When && Then
        given()
                .header("Authorization", "Bearer %s".formatted(accessToken))
                .when()
                .log().all()
                .post("/user/update")
                .then().log().all()
                .statusCode(200)
                .body("id", equalTo("U000001"))
                .body("username", equalTo("bob@mail.com"));
        assertThat(listEventsAggregateRootIdAggregateRootTypeEventType(dataSource)).containsExactly("U000001|UserAggregateRoot|UserRegistered",
                "U000001|UserAggregateRoot|UsernameUpdated");
    }
}
