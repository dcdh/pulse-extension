package com.damdamdeo.pulse.extension.common.deployment.executedby;

import com.damdamdeo.pulse.extension.common.runtime.serialization.Domain;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.job.JobName;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class ExecutedBySerDeTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .overrideConfigKey("quarkus.devservices.enabled", "false")
            .overrideConfigKey("quarkus.http.host-enabled", "false")
            .withConfigurationResource("application.properties");

    @Inject
    ObjectMapper objectMapper;

    @Inject
    @Domain
    ObjectMapper domainObjectMapper;

    public record Actor(ExecutedBy executedBy) {

        public Actor {
            Objects.requireNonNull(executedBy);
        }
    }

    public record ActorJson(Actor actor, String value) {

        String json() {
            // language=json
            return """
                    {
                        "executedBy": "%s"
                    }
                    """.formatted(value);
        }
    }

    @ParameterizedTest
    @MethodSource("executedByJsonValues")
    void shouldSerializeExecutedBy(final String value, final String json) {
        final Actor actor = actorFor(value);
        assertAll(
                () -> assertThat(objectMapper.readTree(objectMapper.writeValueAsString(actor)))
                        .isEqualTo(objectMapper.readTree(json)),
                () -> assertThat(domainObjectMapper.readTree(domainObjectMapper.writeValueAsString(actor)))
                        .isEqualTo(domainObjectMapper.readTree(json))
        );
    }

    @ParameterizedTest
    @MethodSource("executedByJsonValues")
    void shouldDeserializeExecutedBy(final String value, final String json) {
        final Actor actor = actorFor(value);
        assertAll(
                () -> assertThat(objectMapper.readValue(json, Actor.class)).isEqualTo(actor),
                () -> assertThat(domainObjectMapper.readValue(json, Actor.class)).isEqualTo(actor)
        );
    }

    private static final List<ActorJson> ACTORS = List.of(
            new ActorJson(new Actor(ExecutedBy.NotAvailable.INSTANCE), "NA"),
            new ActorJson(new Actor(ExecutedBy.Anonymous.INSTANCE), "A"),
            new ActorJson(new Actor(new ExecutedBy.EndUser(new Username("alice@mail.com"))), "EU:alice@mail.com"),
            new ActorJson(new Actor(new ExecutedBy.ServiceAccount("todo-import")), "SA:todo-import"),
            new ActorJson(new Actor(ExecutedBy.Banned.INSTANCE), "BANNED"),
            new ActorJson(new Actor(new ExecutedBy.Job(new JobName("Cleanup"))), "JOB:Cleanup"));

    private static Stream<Arguments> executedByJsonValues() {
        return ACTORS.stream().map(actor -> Arguments.of(actor.value(), actor.json()));
    }

    private static Actor actorFor(final String value) {
        return ACTORS.stream()
                .filter(fixture -> fixture.value().equals(value))
                .findFirst()
                .orElseThrow()
                .actor();
    }
}
