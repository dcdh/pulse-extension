package com.damdamdeo.pulse.extension.core.executedby;

import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.connecteduser.UsernameEncoded;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(MockitoExtension.class)
public class ExecutedByEncodedTest {

    @Mock
    UsernameDecoder usernameDecoder;

    @Test
    void decodeEndUser() throws UnableToDecodeException {
        // Given
        final ExecutedByEncoded executedByEncoded = new ExecutedByEncoded("EU:encodedalice", TodoAggregateRoot.OWNED_BY_USER_1);
        Mockito.doReturn(new Username("alice@mail.com")).when(usernameDecoder).decode(new UsernameEncoded("encodedalice"), TodoAggregateRoot.OWNED_BY_USER_1);

        // When
        final ExecutedBy executedBy = executedByEncoded.to(usernameDecoder);

        // Then
        assertAll(
                () -> assertThat(executedBy).isInstanceOf(ExecutedBy.EndUser.class),
                () -> assertThat(executedBy.username()).isEqualTo(new Username("alice@mail.com")),
                () -> assertThat(executedBy.value()).isEqualTo("EU:alice@mail.com"));
    }

    @Test
    void shouldEndUserNotBeDecodedWhenPassphraseDoesNotExistAnymore() throws UnableToDecodeException {
        // Given
        final ExecutedByEncoded executedByEncoded = new ExecutedByEncoded("EU:encodedalice", TodoAggregateRoot.OWNED_BY_USER_1);
        Mockito.doThrow(new UnableToDecodeException(new RuntimeException())).when(usernameDecoder)
                .decode(new UsernameEncoded("encodedalice"), TodoAggregateRoot.OWNED_BY_USER_1);

        // When
        final ExecutedBy executedBy = executedByEncoded.to(usernameDecoder);

        // Then
        assertAll(
                () -> assertThat(executedBy).isInstanceOf(ExecutedBy.Undecodable.class),
                () -> assertThat(executedBy.value()).isEqualTo("UNDECODABLE"));
    }

    @Test
    void decodeServiceAccount() {
        // Given
        final ExecutedByEncoded executedByEncoded = new ExecutedByEncoded("SA:cron-job", TodoAggregateRoot.OWNED_BY_USER_1);

        // When
        final ExecutedBy executedBy = executedByEncoded.to(usernameDecoder);

        // Then
        assertAll(
                () -> assertThat(executedBy).isInstanceOf(ExecutedBy.ServiceAccount.class),
                () -> assertThat(((ExecutedBy.ServiceAccount) executedBy).by()).isEqualTo("cron-job"),
                () -> assertThat(executedBy.value()).isEqualTo("SA:cron-job"));
    }

    @Test
    void decodeAnonymous() {
        // Given
        final ExecutedByEncoded executedByEncoded = new ExecutedByEncoded("A", TodoAggregateRoot.OWNED_BY_USER_1);

        // When
        final ExecutedBy executedBy = executedByEncoded.to(usernameDecoder);

        // Then
        assertAll(
                () -> assertThat(executedBy).isSameAs(ExecutedBy.Anonymous.INSTANCE),
                () -> assertThat(executedBy.value()).isEqualTo("A"));
    }

    @Test
    void decodeNotAvailable() {
        // Given
        final ExecutedByEncoded executedByEncoded = new ExecutedByEncoded("NA", TodoAggregateRoot.OWNED_BY_USER_1);

        // When
        final ExecutedBy executedBy = executedByEncoded.to(usernameDecoder);

        // Then
        assertAll(
                () -> assertThat(executedBy).isSameAs(ExecutedBy.NotAvailable.INSTANCE),
                () -> assertThat(executedBy.value()).isEqualTo("NA"));
    }

    @Test
    void decodeBanned() {
        // Given
        final ExecutedByEncoded executedByEncoded = new ExecutedByEncoded("BANNED", TodoAggregateRoot.OWNED_BY_USER_1);

        // When
        final ExecutedBy executedBy = executedByEncoded.to(usernameDecoder);

        // Then
        assertAll(
                () -> assertThat(executedBy).isSameAs(ExecutedBy.Banned.INSTANCE),
                () -> assertThat(executedBy.value()).isEqualTo("BANNED"));
    }
}
