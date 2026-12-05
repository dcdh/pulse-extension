package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

public final class EncryptedByteArraySerializer extends StdSerializer<Encrypted<byte[]>> {

    public EncryptedByteArraySerializer() {
        super(Encrypted.class);
    }

    @Override
    public void serialize(final Encrypted<byte[]> value,
                          final JsonGenerator gen,
                          final SerializationContext context) throws JacksonException {
        context.findValueSerializer(value.payload().getClass())
                .serialize(value.payload(), gen, context);
    }
}
