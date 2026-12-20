package com.damdamdeo.pulse.extension.core.connecteduser.update;

import com.damdamdeo.pulse.extension.core.User;
import com.damdamdeo.pulse.extension.core.UserCheckable;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.UserUpdateUsername;
import com.damdamdeo.pulse.extension.core.connectionidentifier.*;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseException;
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
    CommandHandler<User, UserCheckable, UserId> commandHandler;

    @Mock
    ConnectionIdentifierProvider connectionIdentifierProvider;

    @Mock
    ConnectionIdentifierRepository connectionIdentifierRepository;

    @InjectMocks
    UserUpdateUserNameUseCase useCase;

    @Test
    void shouldUpdateUsernameSuccessfully() throws Exception {
        // Given
        final UserUpdateUsername command = new UserUpdateUsername(UserId.USER_1);
        final ConnectionIdentifier connectionIdentifier = ConnectionIdentifier.from("abcdef123456");
        final Handled<User, UserCheckable, UserId> user = new Handled<>(new User(UserId.USER_1), List.of(), List.of());
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(eq(command), any())).thenReturn(user);

        // When
        final Handled<User, UserCheckable, UserId> result = useCase.execute(command);

        // Then
        assertAll(
                () -> assertEquals(user, result),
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
        final DomainUseCaseException exception = assertThrows(DomainUseCaseException.class, () -> useCase.execute(command));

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
        final Handled<User, UserCheckable, UserId> user = new Handled<>(new User(UserId.USER_1), List.of(), List.of());
        final ConnectionIdentifierRepositoryException cause = new ConnectionIdentifierRepositoryException("msg", new RuntimeException());
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(eq(command), any())).thenReturn(user);
        doThrow(cause)
                .when(connectionIdentifierRepository)
                .store(connectionIdentifier, user.id());

        // When
        final DomainUseCaseException exception = assertThrows(DomainUseCaseException.class, () -> useCase.execute(command));

        // Then
        assertSame(cause, exception.getCause());
    }
}
