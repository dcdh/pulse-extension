package com.damdamdeo.pulse.extension.it.query.todo;

import com.damdamdeo.pulse.extension.common.runtime.serialization.CommonObjectMapperCustomizer;
import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.hashing.Hasher;
import com.damdamdeo.pulse.extension.query.runtime.PulseQueryConfig;
import com.damdamdeo.pulse.extension.query.runtime.gdpr.EncryptionModuleCustomizer;
import com.damdamdeo.pulse.extension.query.runtime.serialization.ProjectionIdObjectMapperCustomizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoObjectMapperCustomizerTest {

    private static final String MASTER_KEY = "0123456789abcdef0123456789abcdef";

    private static final Description DESCRIPTION = new Description("Description confidentielle");

    private static final byte[] ENCRYPTED = "encrypted-description".getBytes(StandardCharsets.UTF_8);

    // language=json
    private static final String JSON = """
            {
              "description_encrypted": "ZW5jcnlwdGVkLWRlc2NyaXB0aW9u"
            }
            """;

    @Mock
    PulseQueryConfig config;

    @Mock
    EncryptionService encryptionService;

    @Mock
    DecryptionService decryptionService;

    @Mock
    Hasher hasher;

    @Mock
    ExecutionContext executionContext;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        when(config.masterKey()).thenReturn(MASTER_KEY);
        final JsonMapper.Builder builder = JsonMapper.builder();
        TodoObjectMapperCustomizer.internal(builder);
        new CommonObjectMapperCustomizer(List.of()).customize(builder);
        new ProjectionIdObjectMapperCustomizer().customize(builder);
        new EncryptionModuleCustomizer(hasher, config, encryptionService, decryptionService).customize(builder);
        objectMapper = builder.build();
    }

    @Test
    void shouldSerializeSensitiveDescription() throws Exception {
        // Given
        stubEncryption();

        // When
        final String json = objectMapper.writeValueAsString(DESCRIPTION);

        // Then
        assertAll(
                () -> assertEquals(objectMapper.readTree(JSON), objectMapper.readTree(json)),
                () -> assertFalse(json.contains(DESCRIPTION.description())),
                () -> verifyNoInteractions(decryptionService, hasher));
    }

    @Test
    void shouldDeserializeSensitiveDescription() throws Exception {
        // Given
        stubDecryption();

        // When
        final Description description = objectMapper.readValue(JSON, Description.class);

        // Then
        assertAll(
                () -> assertEquals(DESCRIPTION, description),
                () -> verify(decryptionService).decrypt(eq(Encrypted.of(ENCRYPTED)), eq(passphrase())),
                () -> verifyNoInteractions(encryptionService, hasher));
    }

    @Test
    void shouldRoundTripSensitiveDescriptionThroughJson() throws Exception {
        // Given
        stubEncryption();
        stubDecryption();

        // When
        final String json = objectMapper.writeValueAsString(DESCRIPTION);
        final Description description = objectMapper.readValue(json, Description.class);

        // Then
        assertAll(
                () -> assertEquals(DESCRIPTION, description),
                () -> assertEquals(objectMapper.readTree(JSON), objectMapper.readTree(json)),
                () -> verifyNoInteractions(hasher));
    }

    @Test
    void shouldRoundTripProjectionThroughJson() throws Exception {
        // Given
        stubEncryption();
        stubDecryption();
        final TodoView todoView = TodoView.newBuilder().with(new Todo() {
            @Override
            public TodoId todoId() {
                return TodoId.USER_1_TODO_1;
            }

            @Override
            public Description description() {
                return DESCRIPTION;
            }

            @Override
            public Status status() {
                return Status.IN_PROGRESS;
            }

            @Override
            public boolean important() {
                return true;
            }

            @Override
            public boolean isInProgress() {
                return false;
            }

            @Override
            public Owner owner() {
                return Owner.USER_2;
            }
        }).build(executionContext);

        // When
        final String json = objectMapper.writeValueAsString(todoView);
        final TodoView restored = objectMapper.readValue(json, TodoView.class);

        // Then
        assertAll(
                () -> assertEquals(todoView, restored),
                () -> assertEquals(objectMapper.readTree(JSON), objectMapper.readTree(json).get("description")),
                () -> assertFalse(json.contains(DESCRIPTION.description())),
                () -> verifyNoInteractions(hasher));
    }

    private void stubEncryption() throws Exception {
        when(encryptionService.encrypt(any(InputStream.class), eq(passphrase()), any()))
                .thenAnswer(invocation -> {
                    final InputStream clearData = invocation.getArgument(0);
                    assertEquals(DESCRIPTION.description(), new String(clearData.readAllBytes(), StandardCharsets.UTF_8));
                    return Encrypted.of(ENCRYPTED);
                });
    }

    private void stubDecryption() throws Exception {
        when(decryptionService.decrypt(eq(Encrypted.of(ENCRYPTED)), eq(passphrase())))
                .thenReturn(new Decrypted<>(DESCRIPTION.description().getBytes(StandardCharsets.UTF_8)));
    }

    private static Passphrase passphrase() {
        return new MasterKey(MASTER_KEY).toPassphrase();
    }
}
