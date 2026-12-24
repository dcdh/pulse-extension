package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.writer.runtime.WriteUseCaseExceptionMapper;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;

public class WriteUseCaseExceptionMapperProcessor {

    @BuildStep
    AdditionalIndexedClassesBuildItem additionalIndexedClasses() {
        return new AdditionalIndexedClassesBuildItem(WriteUseCaseExceptionMapper.class.getName());
    }
}
