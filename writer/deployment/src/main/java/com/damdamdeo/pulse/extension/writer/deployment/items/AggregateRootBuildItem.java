package com.damdamdeo.pulse.extension.writer.deployment.items;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import io.quarkus.builder.item.MultiBuildItem;

import java.util.Objects;

public final class AggregateRootBuildItem extends MultiBuildItem {

    private final Class<? extends AggregateRoot<?, ?>> aggregateRootClazz;
    private final Class<? extends Checkable> checkableClazz;
    private final Class<? extends AggregateId> aggregateIdClazz;

    public AggregateRootBuildItem(final Class<? extends AggregateRoot<?, ?>> aggregateRootClazz,
                                  final Class<? extends Checkable> checkableClazz,
                                  final Class<? extends AggregateId> aggregateIdClazz) {
        this.aggregateRootClazz = Objects.requireNonNull(aggregateRootClazz);
        this.checkableClazz = Objects.requireNonNull(checkableClazz);
        this.aggregateIdClazz = Objects.requireNonNull(aggregateIdClazz);
    }

    public Class<? extends AggregateRoot<?, ?>> aggregateRootClazz() {
        return aggregateRootClazz;
    }

    public Class<? extends Checkable> checkableClazz() {
        return checkableClazz;
    }

    public Class<? extends AggregateId> aggregateIdClazz() {
        return aggregateIdClazz;
    }
}
