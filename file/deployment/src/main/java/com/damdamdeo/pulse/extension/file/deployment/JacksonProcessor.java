package com.damdamdeo.pulse.extension.file.deployment;

import com.damdamdeo.pulse.extension.file.runtime.FileObjectMapperCustomizer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.deployment.annotations.BuildStep;

public class JacksonProcessor {

    @BuildStep
    AdditionalBeanBuildItem additionalBeans() {
        return AdditionalBeanBuildItem.builder().addBeanClasses(FileObjectMapperCustomizer.class).build();
    }

}
