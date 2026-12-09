package com.damdamdeo.pulse.extension.core.usecase.permission;

import com.damdamdeo.pulse.extension.core.Owner;
import com.damdamdeo.pulse.extension.core.OwnerQuery;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.command.MarkTodoAsDone;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrPermissionTest {

    @Mock
    OwnerQuery ownerQuery;

    @Mock
    UserValidity userValidity;

    @Mock
    PermissionExecutionContext permissionExecutionContext;

    private CompositePermission<TodoId, MarkTodoAsDone> userIsOwnerOrValid;
    private final UserId userId = UserId.USER_1;

    @BeforeEach
    void setup() {
        userIsOwnerOrValid = new IsOwnerPermission<MarkTodoAsDone>(userId, ownerQuery)
                .or(new IsUserValidePermission<MarkTodoAsDone>(userId, userValidity));
    }

    @ParameterizedTest
    @MethodSource("provide")
    void shouldAllowPermissionOnAggregateCommandPermissionExecutionContext(final Owner givenOwner, final boolean givenUserValidity, final boolean expected) throws DomainUseCaseException {
        // Given
        doReturn(givenOwner).when(ownerQuery).getByTodoId(TodoId.USER_1_TODO_1);
        doReturn(givenUserValidity).when(userValidity).isValid(userId);

        // When
        final boolean isSatisfiedBy = userIsOwnerOrValid.allow(TodoId.USER_1_TODO_1,
                new MarkTodoAsDone(TodoId.USER_1_TODO_1), permissionExecutionContext);

        // Then
        assertThat(isSatisfiedBy).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("provide")
    void shouldAllowPermissionOnCommandPermissionExecutionContext(final Owner givenOwner, final boolean givenUserValidity, final boolean expected) throws DomainUseCaseException {
        // Given
        doReturn(givenOwner).when(ownerQuery).getByTodoId(TodoId.USER_1_TODO_1);
        doReturn(givenUserValidity).when(userValidity).isValid(userId);

        // When
        final boolean isSatisfiedBy = userIsOwnerOrValid.allow(new MarkTodoAsDone(TodoId.USER_1_TODO_1),
                permissionExecutionContext);

        // Then
        assertThat(isSatisfiedBy).isEqualTo(expected);
    }

    private static Stream<Arguments> provide() {
        return Stream.of(
                Arguments.of(Owner.USER_1, true, true),
                Arguments.of(Owner.USER_1, false, true),
                Arguments.of(new Owner(UserId.USER_2), true, true),
                Arguments.of(new Owner(UserId.USER_2), false, false)
        );
    }
}
