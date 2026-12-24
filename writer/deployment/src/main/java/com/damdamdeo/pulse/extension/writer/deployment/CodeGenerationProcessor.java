package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.connecteduser.registration.AbstractRegistrationWriteUseCase;
import com.damdamdeo.pulse.extension.core.connecteduser.update.AbstractUpdateUserNameWriteUseCase;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.AggregateIdDecomposer;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import com.damdamdeo.pulse.extension.core.usecase.*;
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
import java.util.stream.Stream;

import static com.damdamdeo.pulse.extension.common.deployment.CodeGenerationWriter.writeGeneratedClass;

public class CodeGenerationProcessor {

    @BuildStep
    void generateGuardWriteUseCase(final CombinedIndexBuildItem combinedIndexBuildItem,
                                    final BuildProducer<GeneratedBeanBuildItem> generatedBeanBuildItemBuildProducer,
                                    final OutputTargetBuildItem outputTargetBuildItem) {
        final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Stream.of(AbstractRegistrationWriteUseCase.class, AbstractUpdateUserNameWriteUseCase.class,
                AbstractCreationalWriteUseCase.class, AbstractWriteUseCase.class).forEach(clazz -> {
            combinedIndexBuildItem.getIndex()
                    .getAllKnownSubclasses(clazz)
                    .forEach(WriteUseCaseClassInfo -> {
                        try {
                            final org.jboss.jandex.Type WriteUseCaseInterface = WriteUseCaseClassInfo.superClassType();
                            final ParameterizedType parameterizedType = WriteUseCaseInterface.asParameterizedType();
                            final Class<?> aggregateIdClass = classLoader.loadClass(
                                    parameterizedType.arguments().getFirst().name().toString());

                            final Class<?> commandClass = classLoader.loadClass(
                                    parameterizedType.arguments().get(1).name().toString());

                            final Class<?> aggregateRootClass = classLoader.loadClass(
                                    parameterizedType.arguments().get(2).name().toString());

                            final Class<?> checkableClass = classLoader.loadClass(
                                    parameterizedType.arguments().get(3).name().toString());

                            final Class<?> viewClass = classLoader.loadClass(
                                    parameterizedType.arguments().get(4).name().toString());

                            final Class<?> queryClass = classLoader.loadClass(WriteUseCaseClassInfo.name().toString());
                            try (final ClassCreator beanClassCreator = ClassCreator.builder()
                                    .classOutput(new GeneratedBeanGizmoAdaptor(generatedBeanBuildItemBuildProducer))
                                    .className(queryClass.getName().replaceAll("\\$", "_") + "GuardWriteUseCaseGenerated")
                                    .signature(SignatureBuilder.forClass()
                                            .setSuperClass(
                                                    Type.parameterizedType(
                                                            Type.classType(GuardWriteUseCase.class),
                                                            Type.classType(aggregateIdClass),
                                                            Type.classType(commandClass),
                                                            Type.classType(aggregateRootClass),
                                                            Type.classType(checkableClass),
                                                            Type.classType(viewClass))))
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
                                        AggregateIdDecomposer.class, WriteUseCase.class, DistributedLockManager.class, TraceAppender.class)) {
                                    constructor
                                            .setSignature(SignatureBuilder.forMethod()
                                                    .addParameterType(Type.classType(ExecutionContextProvider.class))
                                                    .addParameterType(Type.classType(BackendUserVisibilityRolesProvider.class))
                                                    .addParameterType(Type.classType(ExecutedByResolver.class))
                                                    .addParameterType(Type.classType(AggregateIdDecomposer.class))
                                                    .addParameterType(Type.parameterizedType(
                                                            Type.classType(WriteUseCase.class),
                                                            Type.classType(aggregateIdClass),
                                                            Type.classType(commandClass),
                                                            Type.classType(aggregateRootClass),
                                                            Type.classType(checkableClass),
                                                            Type.classType(viewClass)))
                                                    .addParameterType(Type.classType(DistributedLockManager.class))
                                                    .addParameterType(Type.classType(TraceAppender.class))
                                                    .build());
                                    constructor.getParameterAnnotations(4).addAnnotation(Any.class);
                                    constructor.getParameterAnnotations(4).addAnnotation(Delegate.class);
                                    constructor.setModifiers(Modifier.PUBLIC);
                                    constructor.invokeSpecialMethod(
                                            MethodDescriptor.ofConstructor(GuardWriteUseCase.class,
                                                    ExecutionContextProvider.class, BackendUserVisibilityRolesProvider.class,
                                                    ExecutedByResolver.class, AggregateIdDecomposer.class, WriteUseCase.class,
                                                    DistributedLockManager.class, TraceAppender.class),
                                            constructor.getThis(),
                                            constructor.getMethodParam(0),
                                            constructor.getMethodParam(1),
                                            constructor.getMethodParam(2),
                                            constructor.getMethodParam(3),
                                            constructor.getMethodParam(4),
                                            constructor.getMethodParam(5),
                                            constructor.getMethodParam(6)
                                    );

                                    constructor.returnValue(null);
                                }

                                writeGeneratedClass(beanClassCreator, outputTargetBuildItem);
                            }
                        } catch (final ClassNotFoundException exception) {
                            throw new RuntimeException(exception);
                        }
                    });
        });
    }
}
