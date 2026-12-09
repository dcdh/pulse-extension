package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.Input;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExecutedByHasAtLeastOneRoleTest {

    @Mock
    Input input;

    @Mock
    ExecutionContext executionContext;

    @Mock
    ExecutionContextProvider executionContextProvider;

    @Mock
    PermissionExecutionContext permissionExecutionContext;

    @Test
    void shouldAllowWhenExecutedByHasOneOfTheRequiredRoles() throws QueryUseCaseException {
        // Given
        final ExecutedByHasAtLeastOneRole<TodoId> permission = new ExecutedByHasAtLeastOneRole<>("ADMIN", "USER");
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(executionContext.hasRole("ADMIN")).thenReturn(false);
        when(executionContext.hasRole("USER")).thenReturn(true);

        // When
        final boolean allowed = permission.allow(ProjectionId.from(TodoId.USER_1_TODO_1), permissionExecutionContext);

        // Then
        assertAll(
                () -> assertTrue(allowed),
                () -> verify(executionContext).hasRole("ADMIN"),
                () -> verify(executionContext).hasRole("USER"),
                () -> verify(executionContextProvider).provide()
        );
    }

    @Test
    void shouldAllowWhenExecutedByHasFirstRequiredRole() throws QueryUseCaseException {
        // Given
        final ExecutedByHasAtLeastOneRole<TodoId> permission = new ExecutedByHasAtLeastOneRole<>("ADMIN", "USER");
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(executionContext.hasRole("ADMIN")).thenReturn(true);

        // When
        final boolean allowed = permission.allow(ProjectionId.from(TodoId.USER_1_TODO_1), permissionExecutionContext);

        // Then
        assertAll(
                () -> assertTrue(allowed),
                () -> verify(executionContext).hasRole("ADMIN"),
                () -> verify(executionContext, never()).hasRole("USER"),
                () -> verify(executionContextProvider).provide()
        );
    }

    @Test
    void shouldDisallowWhenExecutedByHasNoneOfTheRequiredRoles() throws QueryUseCaseException {
        // Given
        final ExecutedByHasAtLeastOneRole<TodoId> permission = new ExecutedByHasAtLeastOneRole<>("ADMIN", "USER");
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(executionContext.hasRole("ADMIN")).thenReturn(false);
        when(executionContext.hasRole("USER")).thenReturn(false);

        // When
        final boolean allowed = permission.allow(ProjectionId.from(TodoId.USER_1_TODO_1), permissionExecutionContext);

        // Then
        assertAll(
                () -> assertFalse(allowed),
                () -> verify(executionContext).hasRole("ADMIN"),
                () -> verify(executionContext).hasRole("USER"),
                () -> verify(executionContextProvider).provide()
        );
    }

    @Test
    void shouldDisallowWhenRequiredRolesAreEmpty() throws QueryUseCaseException {
        // Given
        final ExecutedByHasAtLeastOneRole<TodoId> permission = new ExecutedByHasAtLeastOneRole<>();
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(executionContextProvider.provide()).thenReturn(executionContext);

        // When
        final boolean allowed = permission.allow(ProjectionId.from(TodoId.USER_1_TODO_1), permissionExecutionContext);

        // Then
        assertAll(
                () -> assertFalse(allowed),
                () -> verifyNoInteractions(executionContext),
                () -> verify(executionContextProvider).provide()
        );
    }
}
