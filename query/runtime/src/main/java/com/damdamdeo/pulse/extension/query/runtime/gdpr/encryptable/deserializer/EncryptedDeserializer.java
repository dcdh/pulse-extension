package com.damdamdeo.pulse.extension.query.runtime.gdpr.encryptable.deserializer;

import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.*;
import tools.jackson.databind.util.TokenBuffer;

import java.nio.charset.StandardCharsets;

public class EncryptedDeserializer extends ValueDeserializer<Object> {

    private final PulseQueryConfig pulseQueryConfig;
    private final DecryptionService decryptionService;
    private final ValueDeserializer<Object> delegate;

    public EncryptedDeserializer(final PulseQueryConfig pulseQueryConfig,
                                 final DecryptionService decryptionService) {
        this(pulseQueryConfig, decryptionService, null);
    }

    private EncryptedDeserializer(final PulseQueryConfig pulseQueryConfig,
                                  final DecryptionService decryptionService,
                                  final ValueDeserializer<Object> delegate) {
        this.pulseQueryConfig = pulseQueryConfig;
        this.decryptionService = decryptionService;
        this.delegate = delegate;
    }

    @Override
    public ValueDeserializer<?> createContextual(final DeserializationContext ctxt, final BeanProperty property) {
        final JavaType type = property != null ? property.getType() : ctxt.getContextualType();
        final ValueDeserializer<Object> defaultDelegate = ctxt.findContextualValueDeserializer(type, property);
        return new EncryptedDeserializer(pulseQueryConfig, decryptionService, defaultDelegate);
    }

    @Override
    public Object deserialize(final JsonParser p, final DeserializationContext ctxt) {
        final byte[] decryptedBytes = decrypt(p);
        final String decryptedString = new String(decryptedBytes, StandardCharsets.UTF_8);
        try (final TokenBuffer tb = ctxt.bufferForInputBuffering(p)) {
            tb.writeString(decryptedString);

            try (final JsonParser delegateParser = tb.asParser(ctxt)) {
                delegateParser.nextToken();

                if (delegate != null) {
                    return delegate.deserialize(delegateParser, ctxt);
                }
                return delegateParser.getString();
            }
        }
    }

    private byte[] decrypt(final JsonParser p) {
        try {
            final MasterKey masterKey = new MasterKey(pulseQueryConfig.masterKey());
            final Encrypted<byte[]> encrypted = Encrypted.of(p.getBinaryValue());
            final Decrypted<byte[]> decrypted = decryptionService.decrypt(encrypted, masterKey.toPassphrase());
            return decrypted.payload();
        } catch (final DecryptionException exception) {
            throw DatabindException.from(p, "Unable to decrypt", exception);
        }
    }
}
