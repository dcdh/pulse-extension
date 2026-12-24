package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.common.deployment.items.ValidationErrorBuildItem;
import com.damdamdeo.pulse.extension.core.connecteduser.registration.AbstractRegistrationWriteUseCase;
import com.damdamdeo.pulse.extension.core.connecteduser.update.AbstractUpdateUserNameWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.*;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import org.jboss.jandex.ClassInfo;
import org.jboss.jandex.DotName;
import org.jboss.jandex.Type;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class WriteUseCaseValidationProcessor {

    private static final DotName DOMAIN_USE_CASE = DotName.createSimple(WriteUseCase.class);

    private static final Set<DotName> ALLOWED_DIRECT_IMPLEMENTATIONS = new LinkedHashSet<>();

    static {
        ALLOWED_DIRECT_IMPLEMENTATIONS.add(DotName.createSimple(AbstractWriteUseCase.class));
        ALLOWED_DIRECT_IMPLEMENTATIONS.add(DotName.createSimple(AbstractCreationalWriteUseCase.class));
        ALLOWED_DIRECT_IMPLEMENTATIONS.add(DotName.createSimple(AbstractRegistrationWriteUseCase.class));
        ALLOWED_DIRECT_IMPLEMENTATIONS.add(DotName.createSimple(AbstractUpdateUserNameWriteUseCase.class));
        ALLOWED_DIRECT_IMPLEMENTATIONS.add(DotName.createSimple(GuardWriteUseCase.class));
    }

    @BuildStep
    void validateWriteUseCases(final CombinedIndexBuildItem combinedIndexBuildItem,
                                final BuildProducer<ValidationErrorBuildItem> validationErrors) {
        final Collection<ClassInfo> allKnownImplementations = combinedIndexBuildItem.getIndex().getAllKnownImplementations(DOMAIN_USE_CASE);
        for (final ClassInfo clazz : allKnownImplementations) {
            if (!directlyImplementsWriteUseCase(clazz)) {
                continue;
            }
            if (ALLOWED_DIRECT_IMPLEMENTATIONS.contains(clazz.name())) {
                continue;
            }
            validationErrors.produce(
                    new ValidationErrorBuildItem(
                            new IllegalStateException(
                                    "Illegal WriteUseCase implementation: %s. WriteUseCase may only be implemented by %s"
                                            .formatted(clazz.name(), ALLOWED_DIRECT_IMPLEMENTATIONS))));
        }
    }

    private static boolean directlyImplementsWriteUseCase(final ClassInfo clazz) {
        return clazz.interfaceTypes()
                .stream()
                .map(Type::name)
                .anyMatch(DOMAIN_USE_CASE::equals);
    }
}
