package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.common.deployment.ConnectionIdentifierProcessor;
import com.damdamdeo.pulse.extension.core.connecteduser.registration.AbstractRegistrationWriteUseCase;
import com.damdamdeo.pulse.extension.core.connecteduser.update.AbstractUpdateUserNameWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.AbstractCreationalWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.AbstractWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.GuardWriteUseCase;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.deployment.Capabilities;
import io.quarkus.deployment.Capability;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;

import java.util.ArrayList;
import java.util.List;

public class WriteUseCaseProcessor {

    @BuildStep
    List<AdditionalIndexedClassesBuildItem> indexWriteUseCaseClasses(final Capabilities capabilities) {
        final List<Class<?>> classes = new ArrayList<>();
        classes.add(GuardWriteUseCase.class);
        classes.add(AbstractCreationalWriteUseCase.class);
        classes.add(AbstractWriteUseCase.class);
        if (capabilities.isPresent(Capability.OIDC) && ConnectionIdentifierProcessor.hasQuarkusJdbcPostgresInClassPath.get()) {
            classes.add(AbstractRegistrationWriteUseCase.class);
            classes.add(AbstractUpdateUserNameWriteUseCase.class);
        }
        return classes.stream().map(clazz -> new AdditionalIndexedClassesBuildItem(clazz.getName())).toList();
    }

    @BuildStep
    List<AdditionalBeanBuildItem> registerUseCase(final CombinedIndexBuildItem combinedIndexBuildItem) {
        return combinedIndexBuildItem.getIndex().getAllKnownImplementations(WriteUseCase.class)
                .stream()
                .map(useCase -> AdditionalBeanBuildItem.builder()
                        .addBeanClass(useCase.name().toString())
                        .setDefaultScope(DotNames.SINGLETON)
                        .setUnremovable()
                        .build())
                .toList();
    }
}
