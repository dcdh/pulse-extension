package com.damdamdeo.pulse.extension.build.report.deployment.content;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public record CodeBlock(String source, String content) implements Content {

    public CodeBlock {
        Objects.requireNonNull(source);
        Objects.requireNonNull(content);
    }

    public static CodeBlock fromProperties(final Map<String, String> properties) {
        Objects.requireNonNull(properties);
        return new CodeBlock("properties",
                properties.entrySet().stream().map(property -> property.getKey() + "=" + property.getValue())
                        .collect(Collectors.joining("\n")));
    }

    public static CodeBlock fromYaml(final String content) {
        Objects.requireNonNull(content);
        return new CodeBlock("yaml", content);
    }

    public static CodeBlock fromJson(final Object objectToJsonStringify) throws JacksonException {
        Objects.requireNonNull(objectToJsonStringify);
        final String prettyPrintContent =  JsonMapper.builder()
                .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                .build()
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(objectToJsonStringify);
        return new CodeBlock("json", prettyPrintContent);
    }

    @Override
    public void accept(final Visitor visitor) {
        visitor.visit(this);
    }
}
