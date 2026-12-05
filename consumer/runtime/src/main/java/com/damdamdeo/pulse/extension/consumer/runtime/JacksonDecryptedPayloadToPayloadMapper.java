package com.damdamdeo.pulse.extension.consumer.runtime;

import com.damdamdeo.pulse.extension.core.consumer.DecryptedPayloadToPayloadMapper;
import com.damdamdeo.pulse.extension.core.encryption.Decrypted;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

@Singleton
@Unremovable
@Reserve
@Priority(0)
public final class JacksonDecryptedPayloadToPayloadMapper implements DecryptedPayloadToPayloadMapper<JsonNode> {

    private final ObjectMapper objectMapper;

    public JacksonDecryptedPayloadToPayloadMapper(final ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    @Override
    public JsonNode map(final Decrypted<byte[]> decrypted) throws JacksonException {
        Objects.requireNonNull(decrypted);
        return objectMapper.readTree(decrypted.payload());
    }
}
