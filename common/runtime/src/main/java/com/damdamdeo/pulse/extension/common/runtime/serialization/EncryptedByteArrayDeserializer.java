package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

public final class EncryptedByteArrayDeserializer extends StdDeserializer<Encrypted<byte[]>> {

    public EncryptedByteArrayDeserializer() {
        super(Encrypted.class);
    }

    @Override
    public Encrypted<byte[]> deserialize(final JsonParser p,
                                         final DeserializationContext ctxt) throws JacksonException {
        return Encrypted.of(p.getBinaryValue(ctxt.getBase64Variant()));
    }
}
