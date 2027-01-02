package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CreationalCommand;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.AggregateIdDecomposer;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import com.damdamdeo.pulse.extension.core.usecase.DistributedLockManager;
import com.damdamdeo.pulse.extension.core.usecase.GuardWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.writer.deployment.items.AggregateRootBuildItem;
import io.quarkus.arc.Unremovable;
import io.quarkus.arc.deployment.GeneratedBeanBuildItem;
import io.quarkus.arc.deployment.GeneratedBeanGizmoAdaptor;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;
import io.quarkus.deployment.pkg.builditem.OutputTargetBuildItem;
import io.quarkus.deployment.util.JandexUtil;
import io.quarkus.gizmo.*;
import io.quarkus.gizmo.Type;
import jakarta.annotation.Priority;
import jakarta.decorator.Decorator;
import jakarta.decorator.Delegate;
import jakarta.enterprise.inject.Any;
import org.jboss.jandex.*;

import java.lang.reflect.Modifier;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.damdamdeo.pulse.extension.common.deployment.CodeGenerationWriter.writeGeneratedClass;
import static java.util.stream.Collectors.*;

public class CodeGenerationProcessor {

    @BuildStep
    AdditionalIndexedClassesBuildItem indexGuardContracts() {
        return new AdditionalIndexedClassesBuildItem(Command.class.getName(), CreationalCommand.class.getName(),
                View.class.getName(), WriteUseCase.class.getName());
    }

    @BuildStep
    void generateGuardWriteUseCase(final CombinedIndexBuildItem combinedIndex,
                                   final List<AggregateRootBuildItem> aggregateRoots,
                                   final BuildProducer<GeneratedBeanBuildItem> generatedBeans,
                                   final OutputTargetBuildItem outputTarget) {
        final IndexView index = combinedIndex.getComputingIndex();
        final Map<DotName, List<DotName>> commandsById = typesByAggregateId(index, Command.class);
        final Map<DotName, List<DotName>> viewsById = typesByAggregateId(index, View.class);

        int sequence = 0;
        for (final AggregateRootBuildItem aggregate : aggregateRoots.stream()
                .sorted(Comparator.comparing(item -> item.aggregateRootClazz().getName())).toList()) {
            final DotName aggregateId = DotName.createSimple(aggregate.aggregateIdClazz());
            for (final DotName command : commandsById.getOrDefault(aggregateId, List.of())) {
                for (final DotName view : viewsById.getOrDefault(aggregateId, List.of())) {
                    final Type[] arguments = {
                            Type.classType(aggregateId),
                            Type.classType(command),
                            Type.classType(aggregate.aggregateRootClazz()),
                            Type.classType(aggregate.checkableClazz()),
                            Type.classType(view)
                    };
                    generateDecorator(++sequence, arguments, generatedBeans, outputTarget);
                }
            }
        }
    }

    private static Map<DotName, List<DotName>> typesByAggregateId(final IndexView index, final Class<?> contract) {
        final DotName contractName = DotName.createSimple(contract);
        return Stream.concat(index.getAllKnownImplementations(contractName).stream(),
                        index.getAllKnownSubinterfaces(contractName).stream())
                .map(ClassInfo::name)
                .distinct()
                .sorted()
                .flatMap(type -> {
                    final List<org.jboss.jandex.Type> arguments =
                            JandexUtil.resolveTypeParameters(type, contractName, index);
                    return arguments.size() == 1 && arguments.getFirst().kind() == org.jboss.jandex.Type.Kind.CLASS
                            ? Stream.of(Map.entry(arguments.getFirst().name(), type))
                            : Stream.empty();
                })
                .collect(groupingBy(Map.Entry::getKey, mapping(Map.Entry::getValue, toList())));
    }

    private static void generateDecorator(final int sequence,
                                          final Type[] arguments,
                                          final BuildProducer<GeneratedBeanBuildItem> generatedBeans,
                                          final OutputTargetBuildItem outputTarget) {
        try (final ClassCreator beanClassCreator = ClassCreator.builder()
                .classOutput(new GeneratedBeanGizmoAdaptor(generatedBeans))
                .className(GuardWriteUseCase.class.getName() + "Generated" + sequence)
                .superClass(GuardWriteUseCase.class)
                .signature(SignatureBuilder.forClass()
                        .setSuperClass(Type.parameterizedType(Type.classType(GuardWriteUseCase.class), arguments)))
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
                                .addParameterType(Type.parameterizedType(Type.classType(WriteUseCase.class), arguments))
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

            writeGeneratedClass(beanClassCreator, outputTarget);
        }
    }
}
