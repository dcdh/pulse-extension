package com.damdamdeo.pulse.extension.common.deployment;

import com.damdamdeo.pulse.extension.common.runtime.serialization.SerializerDeserializer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import org.jboss.jandex.ClassInfo;
import org.jboss.jandex.DotName;

import java.util.List;

class SerializerProcessor {

    @BuildStep
    List<AdditionalBeanBuildItem> registerSerializerDeserializers(final CombinedIndexBuildItem combinedIndexBuildItem) {
        return combinedIndexBuildItem.getIndex()
                .getAllKnownSubclasses(SerializerDeserializer.class)
                .stream()
                .map(ClassInfo::name)
                .map(DotName::toString)
                .map(beanClass -> AdditionalBeanBuildItem.builder()
                        .addBeanClass(beanClass)
                        .setDefaultScope(DotNames.APPLICATION_SCOPED)
                        .setUnremovable().build())
                .toList();
    }
}
