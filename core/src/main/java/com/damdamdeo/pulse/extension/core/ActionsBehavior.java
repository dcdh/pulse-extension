package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record ActionsBehavior<T extends Checkable>(CheckableProvider<T> checkableProvider,
                                                   List<Checker<T>> checkers) {

    public ActionsBehavior(final Builder<T> behaviorBuilder) {
        this(behaviorBuilder.checkableProvider, behaviorBuilder.checkers);
    }

    public ActionsBehavior {
        Objects.requireNonNull(checkableProvider);
        Objects.requireNonNull(checkers);
    }

    public static <T extends Checkable> Builder<T> newBuilder() {
        return new Builder<>();
    }

    public List<String> actions(final ExecutionContext executionContext) {
        Objects.requireNonNull(executionContext);
        return checkers.stream()
                .filter(checker -> checker.isSatisfiedBy(checkableProvider.provide(),
                        executionContext))
                .map(Checker::name)
                .toList();
    }

    public static class Builder<T extends Checkable> {

        private CheckableProvider<T> checkableProvider;
        private final List<Checker<T>> checkers = new ArrayList<>();

        public Builder<T> withCheckableProvider(final CheckableProvider<T> checkableProvider) {
            this.checkableProvider = Objects.requireNonNull(checkableProvider);
            return this;
        }

        public Builder<T> addChecker(final Checker<T> checker) {
            Objects.requireNonNull(checker);
            this.checkers.add(checker);
            return this;
        }

        public ActionsBehavior<T> build() {
            return new ActionsBehavior<>(this);
        }
    }
}
