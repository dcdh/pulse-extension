package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.BusinessException;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.ExecutionContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

// Chain of responsibility pattern.
// The first Specification returning false will throw the supplied exception.
public final class Checker<T extends Checkable> {

    private final String name;
    private final List<Step<T>> steps;

    private Checker() {
        throw new UnsupportedOperationException("Use builder");
    }

    private Checker(final String name, final List<Step<T>> steps) {
        this.name = Objects.requireNonNull(name);
        this.steps = Objects.requireNonNull(steps);
    }

    public void check(final T t, final ExecutionContext executionContext) throws BusinessException {
        Objects.requireNonNull(executionContext);
        for (final Step<T> step : steps) {
            if (!step.spec().isSatisfiedBy(t, executionContext)) {
                throw new BusinessException(step.exceptionProvider().apply(t));
            }
        }
    }

    public void check(final Supplier<T> supplier, final ExecutionContext executionContext) throws BusinessException {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(executionContext);
        this.check(supplier.get(), executionContext);
    }

    public boolean isSatisfiedBy(final T t, final ExecutionContext executionContext) {
        Objects.requireNonNull(executionContext);
        for (final Step<T> step : steps) {
            if (!step.spec().isSatisfiedBy(t, executionContext)) {
                return false;
            }
        }
        return true;
    }

    public boolean isSatisfiedBy(final Supplier<T> supplier, final ExecutionContext executionContext) {
        Objects.requireNonNull(supplier);
        return this.isSatisfiedBy(supplier.get(), executionContext);
    }

    public String name() {
        return name;
    }

    // ----------------------------
    // Builder
    // ----------------------------

    public static <T extends Checkable> Builder<T> builder() {
        return new Builder<>();
    }

    public static final class Builder<T extends Checkable> {

        private String name;
        private final List<Step<T>> steps = new ArrayList<>();

        private Builder() {
        }

        public Builder<T> name(final String name) {
            this.name = Objects.requireNonNull(name);
            return this;
        }

        public Builder<T> step(final Step<T> step) {
            Objects.requireNonNull(step);
            steps.add(step);
            return this;
        }

        public Checker<T> build() {
            if (steps.isEmpty()) {
                throw new IllegalStateException("Checker must contain at least one step.");
            }
            return new Checker<>(name, steps);
        }
    }
}
