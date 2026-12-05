package com.damdamdeo.pulse.extension.query.runtime.file;

import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.query.file.*;
import com.damdamdeo.pulse.extension.core.query.file.traceability.DownloadedAt;
import com.damdamdeo.pulse.extension.core.query.file.traceability.DownloadedBy;
import com.damdamdeo.pulse.extension.core.query.file.traceability.Token;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.util.Map;
import java.util.function.Function;

public final class FileValueObjectSerializer extends ValueSerializer<Object> {

    private static final Map<Class<?>, Function<Object, Object>> SERIALIZERS = Map.of(
            FileIdentifier.class, value -> ((FileIdentifier) value).id(),
            Filename.class, value -> ((Filename) value).filename(),
            ContentLength.class, value -> ((ContentLength) value).contentLength(),
            UploadedAt.class, value -> ((UploadedAt) value).at().toString(),
            OwnedBy.class, value -> ((OwnedBy) value).id(),
            UploadedBy.class, value -> ((UploadedBy) value).executedBy().value(),
            Token.class, value -> ((Token) value).value().toString(),
            DownloadedBy.class, value -> ((DownloadedBy) value).executedBy().value(),
            DownloadedAt.class, value -> ((DownloadedAt) value).at().toString()
    );

    @Override
    public void serialize(final Object value,
                          final JsonGenerator generator,
                          final SerializationContext context) throws JacksonException {
        final Function<Object, Object> serializer = SERIALIZERS.get(value.getClass());
        if (serializer == null) {
            context.reportMappingProblem("Unable to serialize type: %s", value.getClass().getName());
            return;
        }
        final Object serializedValue = serializer.apply(value);
        if (serializedValue == null) {
            context.defaultSerializeNullValue(generator);
        } else {
            context.findValueSerializer(serializedValue.getClass())
                    .serialize(serializedValue, generator, context);
        }
    }
}
