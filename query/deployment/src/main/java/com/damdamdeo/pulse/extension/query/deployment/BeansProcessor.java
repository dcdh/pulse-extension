package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.query.GenericQuery;
import com.damdamdeo.pulse.extension.core.query.MultipleResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.PaginatedResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.SingleResultQueryUseCase;
import com.damdamdeo.pulse.extension.query.runtime.QueryUseCaseExceptionMapper;
import com.damdamdeo.pulse.extension.query.runtime.ownedby.JdbcPostgresOwnedByProvider;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.processor.DotNames;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.AdditionalIndexedClassesBuildItem;
import io.quarkus.deployment.builditem.CombinedIndexBuildItem;

import java.util.List;
import java.util.stream.Stream;

public class BeansProcessor {

    @BuildStep
    AdditionalBeanBuildItem additionalBeans() {
        return AdditionalBeanBuildItem.builder()
                .addBeanClasses(JdbcPostgresOwnedByProvider.class)
                .build();
    }

    @BuildStep
    AdditionalIndexedClassesBuildItem additionalIndexedClasses() {
        return new AdditionalIndexedClassesBuildItem(QueryUseCaseExceptionMapper.class.getName());
    }

    @BuildStep
    List<AdditionalBeanBuildItem> registerGenericQuery(final CombinedIndexBuildItem combinedIndexBuildItem) {
        return combinedIndexBuildItem.getIndex().getAllKnownImplementations(GenericQuery.class)
                .stream()
                .map(genericQuery -> AdditionalBeanBuildItem.builder()
                        .addBeanClass(genericQuery.name().toString())
                        .setDefaultScope(DotNames.APPLICATION_SCOPED)
                        .setUnremovable()
                        .build())
                .toList();
    }

    @BuildStep
    List<AdditionalBeanBuildItem> registerQueryUseCase(final CombinedIndexBuildItem combinedIndexBuildItem) {
        return Stream.of(SingleResultQueryUseCase.class, MultipleResultQueryUseCase.class, PaginatedResultQueryUseCase.class)
                .flatMap(clazz -> combinedIndexBuildItem.getIndex().getAllKnownImplementations(clazz)
                        .stream()
                        .filter(queryUseCase -> !queryUseCase.hasAnnotation(DotNames.DECORATOR))
                        .map(scheduledJob -> AdditionalBeanBuildItem.builder()
                                .addBeanClass(scheduledJob.name().toString())
                                .setDefaultScope(DotNames.SINGLETON)
                                .setUnremovable()
                                .build()))
                .toList();
    }
}
