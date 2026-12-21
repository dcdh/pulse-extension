package com.damdamdeo.pulse.extension.consumer.runtime.event;

import com.damdamdeo.pulse.extension.core.BelongsTo;
import com.damdamdeo.pulse.extension.core.consumer.event.EventValue;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.event.EventType;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.UsernameDecoder;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedByEncoded;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.deser.std.StdDeserializer;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Objects;

public record JsonNodeEventValue(@JsonProperty("stored_at") ZonedDateTime storedAt,
                                 @JsonProperty("event_type") String eventType,
                                 @JsonProperty("event_payload") byte[] payload,
                                 @JsonProperty("owned_by") String ownedBy,
                                 @JsonProperty("belongs_to") String belongsTo,
                                 @JsonProperty("executed_by")
                                 @JsonDeserialize(using = ExecutedByDeserializer.class) String executedBy) implements EventValue {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public JsonNodeEventValue {
        Objects.requireNonNull(storedAt);
        Objects.requireNonNull(eventType);
        Objects.requireNonNull(payload);
        Objects.requireNonNull(ownedBy);
        Objects.requireNonNull(belongsTo);
        Objects.requireNonNull(executedBy);
    }

    @Deprecated(forRemoval = true)
    static final class ExecutedByDeserializer extends StdDeserializer<String> {

        ExecutedByDeserializer() {
            super(String.class);
        }

        @Override
        public String deserialize(final JsonParser parser, final DeserializationContext context) {
            final JsonNode value = context.readTree(parser);
            final JsonNode encoded = value.isObject() ? value.path("encoded") : value;
            if (encoded.isTextual()) {
                return encoded.asString();
            }
            return context.reportInputMismatch(String.class,
                    "executed_by must be a string or an object with a string encoded field");
        }
    }

    @Override
    public ZonedDateTime toStoredAt() {
        return storedAt;
    }

    @Override
    public EventType toEventType() {
        return new EventType(eventType);
    }

    @Override
    public Encrypted<byte[]> toEncryptedEventPayload() {
        return Encrypted.of(payload);
    }

    @Override
    public OwnedBy toOwnedBy() {
        return new OwnedBy(ownedBy);
    }

    @Override
    public ExecutedBy toExecutedBy(final UsernameDecoder usernameDecoder) {
        return new ExecutedByEncoded(executedBy, new OwnedBy(ownedBy)).to(usernameDecoder);
    }

    @Override
    public BelongsTo toBelongsTo() {
        return new BelongsTo(belongsTo);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        JsonNodeEventValue that = (JsonNodeEventValue) o;
        return Objects.equals(ownedBy, that.ownedBy)
                && Objects.equals(storedAt, that.storedAt)
                && Objects.equals(eventType, that.eventType)
                && Arrays.equals(payload, that.payload)
                && Objects.equals(belongsTo, that.belongsTo)
                && Objects.equals(executedBy, that.executedBy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(storedAt, eventType, Arrays.hashCode(payload), ownedBy, belongsTo, executedBy);
    }

    @Override
    public String toString() {
        return "JsonNodeEventRecord{" +
                "storedAt=" + storedAt +
                ", eventType='" + eventType + '\'' +
                ", payload=" + Arrays.toString(payload) +
                ", ownedBy='" + ownedBy + '\'' +
                ", belongsTo='" + belongsTo + '\'' +
                ", executedBy='" + executedBy + '\'' +
                '}';
    }
}
