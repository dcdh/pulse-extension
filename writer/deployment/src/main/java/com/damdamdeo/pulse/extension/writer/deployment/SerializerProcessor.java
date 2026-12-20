package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.writer.runtime.serializer.AggregateRootCreatorCustomizer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.deployment.annotations.BuildStep;

public class SerializerProcessor {

    @BuildStep
    AdditionalBeanBuildItem registerAggregateRootCreatorCustomizer() {
        return AdditionalBeanBuildItem.builder()
                .addBeanClass(AggregateRootCreatorCustomizer.class)
                .setDefaultScope(DotNames.APPLICATION_SCOPED)
                .build();
    }
}
