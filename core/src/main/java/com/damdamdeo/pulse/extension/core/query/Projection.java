package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.List;
import java.util.Objects;

public interface Projection<A extends AggregateId, T extends Checkable> {

    ProjectionId<A> id();

    List<Checker<T>> checkers();

    T checkable();

    default List<String> availableActions(final ExecutionContext executionContext) {
        Objects.requireNonNull(executionContext);
        Objects.requireNonNull(checkers());
        return checkers().stream()
                .filter(checker -> checker.isSatisfiedBy(checkable(), executionContext))
                .map(Checker::name)
                .toList();
    }
}
