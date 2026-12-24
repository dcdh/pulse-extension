package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.List;
import java.util.Objects;

/**
 * When defining all actions, checkableProvider from ActionsBehavior MUST always return the aggregate root.
 * Next all checkers must deep dive from it !
 * @param <T>
 */
public interface AvailableActions<T extends Checkable> {

    ActionsBehavior<T> actionBehavior();

    default List<String> availableActions(final ExecutionContext executionContext) {
        Objects.requireNonNull(executionContext);
        return actionBehavior().checkers().stream()
                .filter(checker -> checker.isSatisfiedBy(actionBehavior().checkableProvider().provide(),
                        executionContext))
                .map(Checker::name)
                .toList();
    }
}
