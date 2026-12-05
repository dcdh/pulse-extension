package com.damdamdeo.pulse.extension.query.runtime.serialization;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.*;
import tools.jackson.databind.deser.std.StdDeserializer;

public class ProjectionIdDeserializer extends StdDeserializer<ProjectionId<?>> {

    private final JavaType aggregateType;

    public ProjectionIdDeserializer() {
        this(null);
    }

    private ProjectionIdDeserializer(final JavaType aggregateType) {
        super(ProjectionId.class);
        this.aggregateType = aggregateType;
    }

    @Override
    public ValueDeserializer<?> createContextual(final DeserializationContext context, final BeanProperty property) {
        final JavaType projectionType = context.getContextualType();
        final JavaType linkToType = projectionType == null ? null : projectionType.containedType(0);
        if (linkToType == null || linkToType.isAbstract() || !linkToType.isTypeOrSubTypeOf(AggregateId.class)) {
            return context.reportBadDefinition(projectionType, "ProjectionId requires a concrete AggregateId type parameter");
        }
        return new ProjectionIdDeserializer(linkToType);
    }

    @Override
    public ProjectionId<?> deserialize(final JsonParser parser, final DeserializationContext context) {
        final JsonNode json = parser.readValueAsTree();
        if (!json.path("id").isString() || !json.hasNonNull("linkTo")) {
            return context.reportInputMismatch(ProjectionId.class, "ProjectionId requires id and linkTo properties");
        }
        final String id = json.get("id").stringValue();
        final AggregateId linkTo;
        try (final JsonParser linkToParser = json.get("linkTo").traverse(context)) {
            linkToParser.nextToken();
            linkTo = context.readValue(linkToParser, aggregateType);
        }
        if (!id.startsWith(linkTo.id())) {
            return context.reportInputMismatch(ProjectionId.class, "ProjectionId id must start with linkTo id");
        }
        return id.equals(linkTo.id()) ? ProjectionId.from(linkTo) : ProjectionId.from(() -> id, linkTo);
    }
}
