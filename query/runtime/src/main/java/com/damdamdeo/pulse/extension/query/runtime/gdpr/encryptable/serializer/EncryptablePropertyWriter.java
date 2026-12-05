package com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.serializer;

import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.encryption.EncryptionService;
import com.damdamdeo.pulse.extension.core.encryption.MasterKey;
import com.damdamdeo.pulse.extension.core.encryption.Passphrase;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.BeanPropertyWriter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Objects;

public final class EncryptablePropertyWriter extends BeanPropertyWriter {

    public static final String ENCRYPTED_FIELD_SUFFIX = "_encrypted";

    private final PulseQueryConfig pulseQueryConfig;
    private final EncryptionService encryptionService;

    public EncryptablePropertyWriter(final BeanPropertyWriter base,
                                     final PulseQueryConfig pulseQueryConfig,
                                     final EncryptionService encryptionService) {
        super(base);
        this.pulseQueryConfig = Objects.requireNonNull(pulseQueryConfig);
        this.encryptionService = Objects.requireNonNull(encryptionService);
    }

    @Override
    public void serializeAsProperty(final Object bean,
                                    final JsonGenerator gen,
                                    final SerializationContext context) throws Exception {
        final Object encryptable = get(bean);
        if (encryptable == null) {
            return;
        }
        final ValueSerializer<Object> delegateSerializer = context.findValueSerializer(encryptable.getClass());

        final ByteArrayOutputStream bytesOut = new ByteArrayOutputStream();
        try (final JsonGenerator bufferGen = context.createGenerator(bytesOut)) {
            delegateSerializer.serialize(encryptable, bufferGen, context);
        }

        byte[] jsonBytes = bytesOut.toByteArray();
        // remove '"' at start and '"' at end of json if present. We do not want to encrypt them.
        // Sample: a deserilization of a LocalDateTime having this String value '"2026-07-26T20:47:15"' will not work. It must be '2026-07-26T20:47:15'.
        if (jsonBytes.length >= 2
                && jsonBytes[0] == '"'
                && jsonBytes[jsonBytes.length - 1] == '"') {
            jsonBytes = Arrays.copyOfRange(jsonBytes, 1, jsonBytes.length - 1);
        }

        final Passphrase passphrase = new MasterKey(pulseQueryConfig.masterKey()).toPassphrase();
        final Encrypted<byte[]> encrypted = encryptionService.encrypt(new ByteArrayInputStream(jsonBytes), passphrase,
                encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });
        gen.writeName(getName() + ENCRYPTED_FIELD_SUFFIX);
        gen.writeBinary(encrypted.payload());
    }
}
