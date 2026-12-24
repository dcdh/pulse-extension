package com.damdamdeo.pulse.extension.core.spec;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutedByHasAtLeastOneRoleSpecTest {

    private final ExecutedByHasAtLeastOneRoleSpec<String> specification =
            new ExecutedByHasAtLeastOneRoleSpec<>("admin", "editor");

    @Test
    void shouldBeSatisfiedWhenOnlyOneRequiredRoleMatches() {
        final ExecutionContext executionContext =
                new ExecutionContext(ExecutedBy.Anonymous.INSTANCE, Set.of("editor", "reader"));

        assertTrue(specification.isSatisfiedBy("candidate", executionContext));
    }

    @Test
    void shouldNotBeSatisfiedWhenNoRoleMatches() {
        final ExecutionContext executionContext =
                new ExecutionContext(ExecutedBy.Anonymous.INSTANCE, Set.of("reader"));

        assertFalse(specification.isSatisfiedBy("candidate", executionContext));
    }

    @Test
    void shouldNotBeSatisfiedWhenExecutorHasNoRoles() {
        final ExecutionContext executionContext =
                new ExecutionContext(ExecutedBy.Anonymous.INSTANCE, Set.of());

        assertFalse(specification.isSatisfiedBy("candidate", executionContext));
    }

    @Test
    void shouldNotBeSatisfiedWhenNoRolesAreRequired() {
        final ExecutedByHasAtLeastOneRoleSpec<String> emptySpecification =
                new ExecutedByHasAtLeastOneRoleSpec<>();
        final ExecutionContext executionContext =
                new ExecutionContext(ExecutedBy.Anonymous.INSTANCE, Set.of("admin"));

        assertFalse(emptySpecification.isSatisfiedBy("candidate", executionContext));
    }
}
