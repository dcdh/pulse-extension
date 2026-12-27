package com.damdamdeo.pulse.extension.core.connecteduser.registration;

import com.damdamdeo.pulse.extension.core.UserAggregateRoot;
import com.damdamdeo.pulse.extension.core.UserCheckable;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.UserView;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.command.RegisterUser;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.connectionidentifier.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.hashing.Hash;
import com.damdamdeo.pulse.extension.core.usecase.WriteResult;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractRegistrationWriteUseCaseTest {

    @Mock
    CommandHandler<UserAggregateRoot, UserCheckable, UserId> commandHandler;

    @Mock
    ConnectionIdentifierProvider connectionIdentifierProvider;

    @Mock
    ConnectionIdentifierRepository connectionIdentifierRepository;

    @Mock
    ExecutionContextProvider executionContextProvider;

    @InjectMocks
    UserRegistrationWriteUseCase useCase;

    @Test
    void shouldRegisterUser() throws Exception {
        // Given
        final RegisterUser command = new RegisterUser();
        final ConnectionIdentifier connectionIdentifier = ConnectionIdentifier.from(new Hash<>("0000000000000000000000000000000000000000000000000000000000000000"));

        final Handled<UserAggregateRoot, UserCheckable, UserId> user = new Handled<>(new UserAggregateRoot(UserId.USER_1, new Username("bob@mail.com")), List.of());
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(any(Function.class), eq(command), any())).thenReturn(user);

        // When
        final WriteResult<UserId, UserView> result = useCase.execute(command);

        // Then
        assertAll(
                () -> assertEquals(new WriteResult<>(UserView.newBuilder().with(user.aggregateRoot()).build(),
                        user.id(), List.of()), result),
                () -> verify(connectionIdentifierProvider).provide(),
                () -> verify(commandHandler).handle(any(Function.class), eq(command), any()),
                () -> verify(connectionIdentifierRepository)
                        .store(connectionIdentifier, user.id())
        );
    }

    @Test
    void shouldThrowTechnicalExceptionWhenConnectionIdentifierProviderFails() throws Exception {
        // Given
        final RegisterUser command = new RegisterUser();
        final ConnectionIdentifierProviderException cause = new ConnectionIdentifierProviderException(new RuntimeException());
        when(connectionIdentifierProvider.provide()).thenThrow(cause);

        // When
        final WriteUseCaseException exception = assertThrows(WriteUseCaseException.class, () -> useCase.execute(command));

        // Then
        assertAll(
                () -> assertSame(cause, exception.getCause()),
                () -> verify(connectionIdentifierProvider).provide(),
                () -> verifyNoInteractions(commandHandler),
                () -> verifyNoInteractions(connectionIdentifierRepository)
        );
    }

    @Test
    void shouldThrowTechnicalExceptionWhenRepositoryStoreFails() throws Exception {
        // Given
        final RegisterUser command = new RegisterUser();
        final ConnectionIdentifier connectionIdentifier = ConnectionIdentifier.from(new Hash<>("0000000000000000000000000000000000000000000000000000000000000000"));
        final Handled<UserAggregateRoot, UserCheckable, UserId> user = new Handled<>(new UserAggregateRoot(UserId.USER_1), List.of());
        final ConnectionIdentifierRepositoryException cause = new ConnectionIdentifierRepositoryException("msg", new RuntimeException());
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(any(Function.class), eq(command), any())).thenReturn(user);
        doThrow(cause)
                .when(connectionIdentifierRepository)
                .store(connectionIdentifier, user.id());

        // When
        final WriteUseCaseException exception = assertThrows(WriteUseCaseException.class, () -> useCase.execute(command));

        // Then
        assertAll(
                () -> assertSame(cause, exception.getCause()),
                () -> verify(connectionIdentifierRepository)
                        .store(connectionIdentifier, user.id())
        );
    }

    @Test
    void shouldThrowCommandExceptionWhenConnectionIdentifierAlreadyExists() throws Exception {
        // Given
        final RegisterUser command = new RegisterUser();
        final ConnectionIdentifier connectionIdentifier = ConnectionIdentifier.from(new Hash<>("0000000000000000000000000000000000000000000000000000000000000000"));
        final Handled<UserAggregateRoot, UserCheckable, UserId> user = new Handled<>(new UserAggregateRoot(UserId.USER_1), List.of());
        final DuplicateConnectionIdentifierException cause = new DuplicateConnectionIdentifierException("msg");
        when(connectionIdentifierProvider.provide()).thenReturn(connectionIdentifier);
        when(commandHandler.handle(any(Function.class), eq(command), any())).thenReturn(user);
        doThrow(cause)
                .when(connectionIdentifierRepository)
                .store(connectionIdentifier, user.id());

        // When
        final WriteUseCaseException exception = assertThrows(WriteUseCaseException.class, () -> useCase.execute(command));

        // Then
        assertSame(cause, exception.getCause());
    }
}
