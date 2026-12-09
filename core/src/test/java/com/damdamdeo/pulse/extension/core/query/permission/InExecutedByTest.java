package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.consumer.AnyAggregateId;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InExecutedByTest {

    @Mock
    ExecutionContext executionContext;

    @Mock
    ExecutionContextProvider executionContextProvider;

    @Mock
    AggregateIdDecomposer aggregateIdDecomposer;

    @Mock
    ExecutedByResolver executedByResolver;

    @Mock
    PermissionExecutionContext permissionExecutionContext;

    @Test
    void shouldAllowWhenExecutedByIsEligible() throws QueryUseCaseException, UnableToResolveException {
        // Given
        final InExecutedBy<TodoId> permission = new InExecutedBy<>();
        final ProjectionId<TodoId> projectionId = ProjectionId.from(TodoId.USER_1_TODO_1);
        final Set<AggregateId> uncompoundedAggregateIds = Set.of(TodoChecklistId.USER_1_TODO_1_1, TodoId.USER_1_TODO_1);
        final Set<ExecutedBy> executedByEligibles = Set.of(new ExecutedBy.EndUser(new Username("alice@mail.com")));
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(permissionExecutionContext.aggregateIdDecomposer()).thenReturn(aggregateIdDecomposer);
        when(permissionExecutionContext.executedByResolver()).thenReturn(executedByResolver);
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(executionContext.executedBy()).thenReturn(new ExecutedBy.EndUser(new Username("alice@mail.com")));
        final AnyAggregateId anyAggregateId = AnyAggregateId.from(projectionId.linkTo());
        when(aggregateIdDecomposer.unCompound(anyAggregateId)).thenReturn(uncompoundedAggregateIds);
        when(executedByResolver.resolve(uncompoundedAggregateIds)).thenReturn(executedByEligibles);

        // When
        final boolean allowed = permission.allow(projectionId, permissionExecutionContext);

        // Then
        assertAll(
                () -> assertTrue(allowed),
                () -> verify(permissionExecutionContext).executionContextProvider(),
                () -> verify(permissionExecutionContext).aggregateIdDecomposer(),
                () -> verify(permissionExecutionContext).executedByResolver(),
                () -> verify(executionContext).executedBy(),
                () -> verify(executionContextProvider).provide(),
                () -> verify(aggregateIdDecomposer).unCompound(anyAggregateId),
                () -> verify(executedByResolver).resolve(uncompoundedAggregateIds)

        );
    }

    @Test
    void shouldDisallowWhenExecutedByIsNotEligible() throws QueryUseCaseException, UnableToResolveException {
        // Given
        final InExecutedBy<TodoId> permission = new InExecutedBy<>();
        final ExecutedBy anotherExecutedBy = new ExecutedBy.EndUser(new Username("bob@mail.com"));
        final ProjectionId<TodoId> projectionId = ProjectionId.from(TodoId.USER_1_TODO_1);
        final Set<AggregateId> uncompoundedAggregateIds = Set.of(TodoChecklistId.USER_1_TODO_1_1, TodoId.USER_1_TODO_1);
        final Set<ExecutedBy> executedByEligibles = Set.of(anotherExecutedBy);
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(permissionExecutionContext.aggregateIdDecomposer()).thenReturn(aggregateIdDecomposer);
        when(permissionExecutionContext.executedByResolver()).thenReturn(executedByResolver);
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(executionContext.executedBy()).thenReturn(new ExecutedBy.EndUser(new Username("alice@mail.com")));
        final AnyAggregateId anyAggregateId = AnyAggregateId.from(projectionId.linkTo());
        when(aggregateIdDecomposer.unCompound(anyAggregateId)).thenReturn(uncompoundedAggregateIds);
        when(executedByResolver.resolve(uncompoundedAggregateIds)).thenReturn(executedByEligibles);

        // When
        final boolean allowed = permission.allow(projectionId, permissionExecutionContext);

        // Then
        assertAll(
                () -> assertFalse(allowed),
                () -> verify(permissionExecutionContext).executionContextProvider(),
                () -> verify(permissionExecutionContext).aggregateIdDecomposer(),
                () -> verify(permissionExecutionContext).executedByResolver(),
                () -> verify(executionContext).executedBy(),
                () -> verify(executionContextProvider).provide(),
                () -> verify(aggregateIdDecomposer).unCompound(anyAggregateId),
                () -> verify(executedByResolver).resolve(uncompoundedAggregateIds)
        );
    }

    @Test
    void shouldResolveUncompoundedAggregateIds() throws QueryUseCaseException, UnableToResolveException {
        // Given
        final InExecutedBy<TodoId> permission = new InExecutedBy<>();
        final ProjectionId<TodoId> projectionId = ProjectionId.from(TodoId.USER_1_TODO_1);
        final Set<AggregateId> uncompoundedAggregateIds = Set.of(TodoChecklistId.USER_1_TODO_1_1, TodoId.USER_1_TODO_1);
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(permissionExecutionContext.aggregateIdDecomposer()).thenReturn(aggregateIdDecomposer);
        when(permissionExecutionContext.executedByResolver()).thenReturn(executedByResolver);
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(executionContext.executedBy()).thenReturn(new ExecutedBy.EndUser(new Username("alice@mail.com")));
        final AnyAggregateId anyAggregateId = AnyAggregateId.from(projectionId.linkTo());
        when(aggregateIdDecomposer.unCompound(anyAggregateId)).thenReturn(uncompoundedAggregateIds);
        when(executedByResolver.resolve(uncompoundedAggregateIds))
                .thenReturn(Set.of(new ExecutedBy.EndUser(new Username("alice@mail.com"))));

        // When
        permission.allow(projectionId, permissionExecutionContext);

        // Then
        assertAll(
                () -> verify(permissionExecutionContext).executionContextProvider(),
                () -> verify(permissionExecutionContext).aggregateIdDecomposer(),
                () -> verify(permissionExecutionContext).executedByResolver(),
                () -> verify(executionContext).executedBy(),
                () -> verify(executionContextProvider).provide(),
                () -> verify(aggregateIdDecomposer).unCompound(anyAggregateId),
                () -> verify(executedByResolver).resolve(uncompoundedAggregateIds)
        );
    }

    @Test
    void shouldThrowQueryExceptionWhenExecutedByCannotBeResolved() throws QueryUseCaseException, UnableToResolveException {
        // Given
        final InExecutedBy<TodoId> permission = new InExecutedBy<>();
        final ProjectionId<TodoId> projectionId = ProjectionId.from(TodoId.USER_1_TODO_1);
        final Set<AggregateId> uncompoundedAggregateIds = Set.of(TodoChecklistId.USER_1_TODO_1_1, TodoId.USER_1_TODO_1);
        final UnableToResolveException cause = new UnableToResolveException(new RuntimeException("Unable to resolve executed by"));
        when(permissionExecutionContext.executionContextProvider()).thenReturn(executionContextProvider);
        when(permissionExecutionContext.aggregateIdDecomposer()).thenReturn(aggregateIdDecomposer);
        when(permissionExecutionContext.executedByResolver()).thenReturn(executedByResolver);
        final AnyAggregateId anyAggregateId = AnyAggregateId.from(projectionId.linkTo());
        when(aggregateIdDecomposer.unCompound(anyAggregateId)).thenReturn(uncompoundedAggregateIds);
        when(executedByResolver.resolve(uncompoundedAggregateIds)).thenThrow(cause);

        // When
        final QueryUseCaseException exception = Assertions.assertThrows(
                QueryUseCaseException.class,
                () -> permission.allow(projectionId, permissionExecutionContext));

        // Then
        assertAll(
                () -> assertEquals(QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE, exception.queryUseCaseExceptionCode()),
                () -> assertSame(cause, exception.getCause()),
                () -> verify(permissionExecutionContext).executionContextProvider(),
                () -> verify(permissionExecutionContext).aggregateIdDecomposer(),
                () -> verify(permissionExecutionContext).executedByResolver(),
                () -> verify(executionContextProvider).provide()
        );
    }
}
