package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.UnauthorizedException;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.guard.SingleResultGuardQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.permission.Everyone;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;
import com.damdamdeo.pulse.extension.core.query.permission.VisibilityRoleRestricted;
import com.damdamdeo.pulse.extension.core.traceability.ExecutionStatus;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppenderException;
import com.damdamdeo.pulse.extension.core.traceability.TraceabilityDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuardQueryUseCaseTest {

    private static final Input INPUT = new SampleInput();

    @Mock
    SingleResult<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable> result;

    @Mock
    ExecutionContextProvider executionContextProvider;

    @Mock
    BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider;

    @Mock
    ExecutedByResolver executedByResolver;

    @Mock
    SingleResultQueryUseCase<TodoId, Input, Projection<TodoId, TodoCheckable>, SingleResult<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable>, TodoCheckable> decorated;

    @Mock
    TraceAppender traceAppender;

    private SingleResultGuardQueryUseCase<TodoId, Input, Projection<TodoId, TodoCheckable>, SingleResult<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable>, TodoCheckable> guardQuery;

    @BeforeEach
    void setUp() {
        guardQuery = new SingleResultGuardQueryUseCase<>(executionContextProvider, backendUserVisibilityRolesProvider,
                executedByResolver, decorated, traceAppender) {
        };
    }

    @Test
    void shouldReturnResultWhenEveryoneAllowsAccess() throws QueryUseCaseException {
        // Given
        when(decorated.permissions()).thenReturn(List.of(new Everyone<>()));
        when(decorated.execute(INPUT)).thenReturn(result);
        when(decorated.traceabilityDetails()).thenReturn(TraceabilityDetails.INVOLVED_ONLY);

        // When
        final SingleResult<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable> executed = guardQuery.execute(INPUT);

        // Then
        assertAll(
                () -> assertSame(result, executed),
                () -> verify(decorated).execute(INPUT),
                () -> verify(decorated).traceabilityDetails(),
                () -> verify(traceAppender).append(INPUT, result.projections(), ExecutionStatus.SUCCESS,
                        TraceabilityDetails.INVOLVED_ONLY)
        );
    }

    @Test
    void shouldReturnResultFromFirstAudienceThatAllowsAccess() throws QueryUseCaseException {
        // Given
        when(decorated.execute(INPUT)).thenReturn(result);
        final VisibilityRoleRestricted<TodoId> visibilityRoleRestricted = new VisibilityRoleRestricted<>();
        when(decorated.permissions()).thenReturn(List.of(visibilityRoleRestricted, new Everyone<>()));
        when(decorated.execute(INPUT)).thenReturn(result);
        when(decorated.traceabilityDetails()).thenReturn(TraceabilityDetails.INVOLVED_ONLY);

        // When
        final Result<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable> executed = guardQuery.execute(INPUT);

        // Then
        assertAll(
                () -> assertSame(result, executed),
                () -> verify(decorated).execute(INPUT),
                () -> verify(decorated).traceabilityDetails(),
                () -> verify(traceAppender).append(INPUT, result.projections(), ExecutionStatus.SUCCESS,
                        TraceabilityDetails.INVOLVED_ONLY),
                () -> verify(decorated).execute(any())
        );
    }

    @Test
    void shouldExecutePermissionsInPriorityOrder() throws QueryUseCaseException {
        // Given
        when(decorated.execute(INPUT)).thenReturn(result);
        final VisibilityRoleRestricted<TodoId> visibilityRoleRestricted = new VisibilityRoleRestricted<>();
        when(decorated.permissions()).thenReturn(List.of(new Everyone<>(), visibilityRoleRestricted));
        when(decorated.execute(INPUT)).thenReturn(result);
        when(decorated.traceabilityDetails()).thenReturn(TraceabilityDetails.INVOLVED_ONLY);

        // When
        final SingleResult<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable> executed = guardQuery.execute(INPUT);

        // Then
        assertAll(
                () -> assertSame(result, executed),
                () -> verify(decorated).execute(INPUT),
                () -> verify(decorated).traceabilityDetails(),
                () -> verify(traceAppender).append(INPUT, result.projections(), ExecutionStatus.SUCCESS,
                        TraceabilityDetails.INVOLVED_ONLY),
                () -> verify(decorated).execute(any())
        );
    }

    @Test
    void shouldNotExecuteFollowingPermissionsWhenEveryoneAllowsAccess() throws QueryUseCaseException {
        // Given
        when(decorated.permissions()).thenReturn(List.of(new Everyone<>(), new VisibilityRoleRestricted<>()));
        when(decorated.execute(INPUT)).thenReturn(result);

        // When
        final SingleResult<TodoId, Projection<TodoId, TodoCheckable>, TodoCheckable> executed = guardQuery.execute(INPUT);

        // Then
        assertAll(
                () -> assertSame(result, executed),
                () -> verify(decorated).execute(INPUT),
                () -> verifyNoInteractions(executionContextProvider, backendUserVisibilityRolesProvider,
                        executedByResolver)
        );
    }

    @Test
    void shouldThrowUnauthorizedExceptionWhenNoAudienceAllowsAccess() throws QueryUseCaseException {
        // Given
        doReturn(Set.of(ProjectionId.from(TodoId.USER_1_TODO_1))).when(result).projectionIds();
        when(decorated.execute(INPUT)).thenReturn(result);
        final ExecutionContext executionContext = new ExecutionContext(
                new ExecutedBy.ServiceAccount("backend"), Set.of("reader"));
        when(decorated.permissions()).thenReturn(List.of(new VisibilityRoleRestricted<>()));
        when(executionContextProvider.provide()).thenReturn(executionContext);
        when(backendUserVisibilityRolesProvider.provide()).thenReturn(List.of("admin"));
        when(decorated.traceabilityDetails()).thenReturn(TraceabilityDetails.INVOLVED_ONLY);

        // When / Then
        assertAll(
                () -> assertThatThrownBy(() -> guardQuery.execute(INPUT))
                        .isExactlyInstanceOf(QueryUseCaseException.class)
                        .cause()
                        .isExactlyInstanceOf(UnauthorizedException.class),
                () -> verify(decorated).permissions(),
                () -> verify(decorated).traceabilityDetails(),
                () -> verify(traceAppender).append(
                        INPUT,
                        result.projections(),
                        ExecutionStatus.FAILED_UNAUTHORIZED,
                        TraceabilityDetails.INVOLVED_ONLY
                ),
                () -> verify(decorated).execute(any()),
                () -> verify(result, times(1)).projectionIds()
        );
    }

    @Test
    void shouldAppendTraceWhenAccessIsGranted() throws QueryUseCaseException, TraceAppenderException {
        // Given
        when(decorated.permissions()).thenReturn(List.of(new Everyone<>()));
        when(decorated.execute(INPUT)).thenReturn(result);
        when(decorated.traceabilityDetails()).thenReturn(TraceabilityDetails.INVOLVED_ONLY);

        // When
        guardQuery.execute(INPUT);

        // Then
        verify(traceAppender).append(INPUT, result.projections(), ExecutionStatus.SUCCESS,
                TraceabilityDetails.INVOLVED_ONLY);
    }

    @Test
    void shouldThrowInfrastructureFailureWhenTraceAppendingFails() throws QueryUseCaseException, TraceAppenderException {
        // Given
        when(decorated.permissions()).thenReturn(List.of(new Everyone<>()));
        when(decorated.execute(INPUT)).thenReturn(result);
        when(decorated.traceabilityDetails()).thenReturn(TraceabilityDetails.INVOLVED_ONLY);
        doThrow(new TraceAppenderException(new RuntimeException("Something wrong happened")))
                .when(traceAppender).append(eq(INPUT), any(), eq(ExecutionStatus.SUCCESS),
                        eq(TraceabilityDetails.INVOLVED_ONLY));

        // When / Then
        final QueryUseCaseException exception = assertThrows(QueryUseCaseException.class, () -> guardQuery.execute(INPUT));

        assertAll(
                () -> assertEquals(QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE, exception.queryUseCaseExceptionCode()),
                () -> verify(decorated).execute(INPUT),
                () -> verify(decorated).traceabilityDetails(),
                () -> verify(traceAppender).append(any(Input.class), any(), any(), any())
        );
    }

    @Test
    void shouldDelegatePermissions() {
        // Given
        final List<Permission<TodoId>> permissions = List.of(new Everyone<>(), new VisibilityRoleRestricted<>());
        when(decorated.permissions()).thenReturn(permissions);

        // When
        final List<Permission<TodoId>> result = guardQuery.permissions();

        // Then
        assertSame(permissions, result);
    }
}
