package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.ExecutionContext;

import java.util.Objects;
import java.util.Set;

public final class ExecutedByHasAtLeastOneRoleSpec<T> implements CompositeSpecification<T> {

    private final String[] roles;

    public ExecutedByHasAtLeastOneRoleSpec(final String... roles) {
        this.roles = Objects.requireNonNull(roles);
    }

    @Override
    public boolean isSatisfiedBy(final T t, final ExecutionContext executionContext) {
        return executionContext.hasAnyRole(Set.of(roles));
    }
}
