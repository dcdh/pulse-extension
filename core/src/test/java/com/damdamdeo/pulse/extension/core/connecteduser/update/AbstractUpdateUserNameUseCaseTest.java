package com.damdamdeo.pulse.extension.core.connecteduser.update;

import com.damdamdeo.pulse.extension.core.UserAggregateRoot;
import com.damdamdeo.pulse.extension.core.UserCheckable;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.UserView;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.UserUpdateUsername;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.connectionidentifier.*;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractUpdateUserNameUseCaseTest {

    @Mock
    CommandHandler<UserAggregateRoot, UserCheckable, UserId> commandHandler;

    @Mock
    ConnectionIdentifierProvider connectionIdentifierProvider;

    @Mock
    ConnectionIdentifierRepository connectionIdentifierRepository;

    @InjectMocks
    UserUpdateUserNameWriteUseCase useCase;

    @Test
    void shouldUpdateUsernameSuccessfully() throws Exception {
        // Given
        final UserUpdateUsername command = new UserUpdateUsername(UserId.USER_1);
        final ConnectionIdentifier connectionIdentifier = ConnectionIdentifier.from("abcdef123456");
        final Handled<UserAggregateRoot, UserCheckable, UserId> user = new Handled<>(
                new UserAggregateRoot(UserId.USER_1, new Username("bob@mail.com")), List.of());
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(eq(command), any())).thenReturn(user);

        // When
        final WriteResult<UserId, UserView> result = useCase.execute(command);

        // Then
        assertAll(
                () -> assertEquals(new WriteResult<>(UserView.newBuilder().with(user.aggregateRoot()).build(), user.id(),
                        List.of()), result),
                () -> verify(connectionIdentifierProvider).provide(),
                () -> verify(commandHandler).handle(eq(command), any()),
                () -> verify(connectionIdentifierRepository).store(connectionIdentifier, user.id())
        );
    }

    @Test
    void shouldThrowTechnicalExceptionWhenConnectionIdentifierProviderFails() throws Exception {
        // Given
        final UserUpdateUsername command = new UserUpdateUsername(UserId.USER_1);
        final ConnectionIdentifierProviderException cause = new ConnectionIdentifierProviderException(new RuntimeException());
        when(connectionIdentifierProvider.provide()).thenThrow(cause);

        // When
        final WriteUseCaseException exception = assertThrows(WriteUseCaseException.class, () -> useCase.execute(command));

        // Then
        assertAll(
                () -> assertSame(cause, exception.getCause()),
                () -> verifyNoInteractions(commandHandler),
                () -> verifyNoInteractions(connectionIdentifierRepository)
        );
    }

    @Test
    void shouldThrowTechnicalExceptionWhenRepositoryFails() throws Exception {
        // Given
        final UserUpdateUsername command = new UserUpdateUsername(UserId.USER_1);
        final ConnectionIdentifier connectionIdentifier = ConnectionIdentifier.from("abcdef123456");
        final Handled<UserAggregateRoot, UserCheckable, UserId> user = new Handled<>(
                new UserAggregateRoot(UserId.USER_1, new Username("bob@mail.com")), List.of());
        final ConnectionIdentifierRepositoryException cause = new ConnectionIdentifierRepositoryException("msg", new RuntimeException());
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(eq(command), any())).thenReturn(user);
        doThrow(cause)
                .when(connectionIdentifierRepository)
                .store(connectionIdentifier, user.id());

        // When
        final WriteUseCaseException exception = assertThrows(WriteUseCaseException.class, () -> useCase.execute(command));

        // Then
        assertSame(cause, exception.getCause());
    }
}
