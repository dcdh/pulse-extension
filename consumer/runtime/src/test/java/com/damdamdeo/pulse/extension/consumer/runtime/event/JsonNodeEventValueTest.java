package com.damdamdeo.pulse.extension.consumer.runtime.event;

import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;

class JsonNodeEventValueTest {

    @Test
    void shouldConvert() {
        // Given

        // When
        final JsonNodeEventValue jsonNodeEventValue = new JsonNodeEventValue(
                ZonedDateTime.of(LocalDate.of(1970, Month.JANUARY, 12), LocalTime.of(13, 46, 40), ZoneOffset.UTC),
                "eventType",
                "payload".getBytes(StandardCharsets.UTF_8),
                "ownedBy",
                "belongsTo",
                "executedBy");

        // Then
        assertThat(jsonNodeEventValue.toStoredAt().toString()).isEqualTo("1970-01-12T13:46:40Z");
    }

    @Test
    void shouldReadExecutedByAsAStringOrAnEncodedRecord() {
        final JsonMapper mapper = JsonMapper.builder().build();
        final JsonNodeEventValue event = new JsonNodeEventValue(
                ZonedDateTime.parse("2026-01-01T00:00:00Z"),
                "eventType", new byte[]{1}, "owner", "belongsTo", "EU:encoded");
        final String legacyJson = mapper.writeValueAsString(event);
        final var eventJson = mapper.readTree(legacyJson).asObject();
        eventJson.set("executed_by", mapper.valueToTree(new ExecutedByEncoded("EU:encoded", new OwnedBy("owner"))));

        assertThat(mapper.readValue(legacyJson, JsonNodeEventValue.class)).isEqualTo(event);
        assertThat(mapper.treeToValue(eventJson, JsonNodeEventValue.class)).isEqualTo(event);
    }
}
