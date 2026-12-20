package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.MultipleResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.PaginatedResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.SingleResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.guard.MultipleResultGuardQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.guard.PaginatedResultGuardQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.guard.SingleResultGuardQueryUseCase;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import io.quarkus.arc.Unremovable;
import io.quarkus.arc.deployment.GeneratedBeanBuildItem;
import io.quarkus.arc.deployment.GeneratedBeanGizmoAdaptor;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.pkg.builditem.OutputTargetBuildItem;
import io.quarkus.gizmo.*;
import jakarta.annotation.Priority;
import jakarta.decorator.Decorator;
import jakarta.decorator.Delegate;
import jakarta.enterprise.inject.Any;
import org.jboss.jandex.AnnotationInstance;
import org.jboss.jandex.AnnotationValue;
import org.jboss.jandex.DotName;
import org.jboss.jandex.ParameterizedType;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Objects;

import static com.damdamdeo.pulse.extension.common.deployment.CodeGenerationWriter.writeGeneratedClass;

public class CodeGenerationProcessor {

    record TargetClassByGuard(Class<?> targetClass, Class<?> guardQueryClass) {

        TargetClassByGuard {
            Objects.requireNonNull(targetClass);
            Objects.requireNonNull(guardQueryClass);
        }
    }

    @BuildStep
    void generateGuardQuery(final CombinedIndexBuildItem combinedIndexBuildItem,
                            final BuildProducer<GeneratedBeanBuildItem> generatedBeanBuildItemBuildProducer,
                            final OutputTargetBuildItem outputTargetBuildItem) {
        List.of(new TargetClassByGuard(SingleResultQueryUseCase.class, SingleResultGuardQueryUseCase.class),
                        new TargetClassByGuard(MultipleResultQueryUseCase.class, MultipleResultGuardQueryUseCase.class),
                        new TargetClassByGuard(PaginatedResultQueryUseCase.class, PaginatedResultGuardQueryUseCase.class))
                .forEach(targetClassByGuard -> generateGuardQuery(
                        targetClassByGuard.targetClass, targetClassByGuard.guardQueryClass,
                        combinedIndexBuildItem, generatedBeanBuildItemBuildProducer, outputTargetBuildItem));
    }

    private void generateGuardQuery(final Class<?> targetClass,
                                    final Class<?> guardQueryClass,
                                    final CombinedIndexBuildItem combinedIndexBuildItem,
                                    final BuildProducer<GeneratedBeanBuildItem> generatedBeanBuildItemBuildProducer,
                                    final OutputTargetBuildItem outputTargetBuildItem) {
        final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        combinedIndexBuildItem.getIndex()
                .getAllKnownImplementations(targetClass)
                .forEach(queryClassInfo -> {
                    try {
                        final org.jboss.jandex.Type queryInterface = queryClassInfo.interfaceTypes().stream()
                                .filter(t -> t.name().equals(DotName.createSimple(targetClass)))
                                .findFirst()
                                .orElseThrow(() -> new IllegalStateException(
                                        "Should not be here %s %s!".formatted(targetClass, queryClassInfo)));
                        final ParameterizedType parameterizedType = queryInterface.asParameterizedType();
                        final Class<?> aggregateIdClass = classLoader.loadClass(
                                parameterizedType.arguments().getFirst().name().toString());
                        final Class<?> inputClass = classLoader.loadClass(
                                parameterizedType.arguments().get(1).name().toString());

                        final Class<?> projectionClass = classLoader.loadClass(
                                parameterizedType.arguments().get(2).name().toString());

                        final Class<?> resultClass = classLoader.loadClass(
                                parameterizedType.arguments().get(3).name().toString());

                        final Class<?> checkableClass = classLoader.loadClass(
                                parameterizedType.arguments().get(4).name().toString());

                        final Class<?> queryClass = classLoader.loadClass(queryClassInfo.name().toString());
                        try (final ClassCreator beanClassCreator = ClassCreator.builder()
                                .classOutput(new GeneratedBeanGizmoAdaptor(generatedBeanBuildItemBuildProducer))
                                .className(queryClass.getName().replaceAll("\\$", "_") + "GuardQueryGenerated")
                                .signature(SignatureBuilder.forClass()
                                        .setSuperClass(
                                                Type.parameterizedType(
                                                        Type.classType(guardQueryClass),
                                                        Type.classType(aggregateIdClass),
                                                        Type.classType(inputClass),
                                                        Type.classType(projectionClass),
                                                        Type.parameterizedType(Type.classType(resultClass),
                                                                Type.classType(aggregateIdClass),
                                                                Type.classType(projectionClass),
                                                                Type.classType(checkableClass)),
                                                        Type.classType(checkableClass))))
                                .setFinal(true)
                                .build()) {
                            beanClassCreator.addAnnotation(Unremovable.class);
                            beanClassCreator.addAnnotation(Decorator.class);

                            beanClassCreator.addAnnotation(AnnotationInstance.create(
                                    DotName.createSimple(Priority.class),
                                    null,
                                    new AnnotationValue[]{AnnotationValue.createIntegerValue("value", 1)}
                            ));

                            try (final MethodCreator constructor = beanClassCreator.getMethodCreator("<init>", void.class,
                                    ExecutionContextProvider.class, BackendUserVisibilityRolesProvider.class, ExecutedByResolver.class,
                                    targetClass, TraceAppender.class)) {
                                constructor
                                        .setSignature(SignatureBuilder.forMethod()
                                                .addParameterType(Type.classType(ExecutionContextProvider.class))
                                                .addParameterType(Type.classType(BackendUserVisibilityRolesProvider.class))
                                                .addParameterType(Type.classType(ExecutedByResolver.class))
                                                .addParameterType(Type.parameterizedType(
                                                        Type.classType(targetClass),
                                                        Type.classType(aggregateIdClass),
                                                        Type.classType(inputClass),
                                                        Type.classType(projectionClass),
                                                        Type.parameterizedType(Type.classType(resultClass),
                                                                Type.classType(aggregateIdClass),
                                                                Type.classType(projectionClass),
                                                                Type.classType(checkableClass)),
                                                        Type.classType(checkableClass)))
                                                .addParameterType(Type.classType(TraceAppender.class))
                                                .build());
                                constructor.getParameterAnnotations(3).addAnnotation(Any.class);
                                constructor.getParameterAnnotations(3).addAnnotation(Delegate.class);
                                constructor.setModifiers(Modifier.PUBLIC);
                                constructor.invokeSpecialMethod(
                                        MethodDescriptor.ofConstructor(guardQueryClass,
                                                ExecutionContextProvider.class, BackendUserVisibilityRolesProvider.class,
                                                ExecutedByResolver.class, targetClass, TraceAppender.class),
                                        constructor.getThis(),
                                        constructor.getMethodParam(0),
                                        constructor.getMethodParam(1),
                                        constructor.getMethodParam(2),
                                        constructor.getMethodParam(3),
                                        constructor.getMethodParam(4)
                                );

                                constructor.returnValue(null);
                            }

                            writeGeneratedClass(beanClassCreator, outputTargetBuildItem);
                        }
                    } catch (final ClassNotFoundException exception) {
                        throw new RuntimeException(exception);
                    }
                });
    }
}
