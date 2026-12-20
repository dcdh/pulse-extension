package com.damdamdeo.pulse.extension.writer.runtime.serializer;

import com.damdamdeo.pulse.extension.common.runtime.serialization.DomainObjectMapperCustomizer;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.fasterxml.jackson.annotation.JsonCreator;
import tools.jackson.databind.cfg.MapperConfig;
import tools.jackson.databind.introspect.AnnotatedClass;
import tools.jackson.databind.introspect.JacksonAnnotationIntrospector;
import tools.jackson.databind.introspect.PotentialCreator;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class AggregateRootCreatorCustomizer implements DomainObjectMapperCustomizer {

    @Override
    public void customize(final JsonMapper.Builder builder) {
        builder.addModule(new SimpleModule("PulseAggregateRootCreators") {
            @Override
            public void setupModule(final SetupContext context) {
                super.setupModule(context);
                context.insertAnnotationIntrospector(new AggregateRootCreatorIntrospector());
            }
        });
    }

    private static final class AggregateRootCreatorIntrospector extends JacksonAnnotationIntrospector {

        @Override
        public PotentialCreator findPreferredCreator(final MapperConfig<?> config,
                                                     final AnnotatedClass type,
                                                     final List<PotentialCreator> constructors,
                                                     final List<PotentialCreator> factoryMethods,
                                                     final Optional<PotentialCreator> existingCreator) {
            if (existingCreator.isPresent() || !AggregateRoot.class.isAssignableFrom(type.getRawType())) {
                return null;
            }
            return constructors.stream()
                    .filter(creator -> creator.paramCount() > 0)
                    .filter(creator -> !creator.isAnnotated())
                    .map(creator -> creator.introspectParamNames(config))
                    .filter(creator -> creator.hasNameOrInjectForAllParams(config))
                    .max(Comparator.comparingInt(PotentialCreator::paramCount))
                    .map(creator -> creator.overrideMode(JsonCreator.Mode.PROPERTIES))
                    .orElse(null);
        }
    }
}
