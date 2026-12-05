package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.PassphraseSample;
import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.event.EventStoreException;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class PostgresEncryptionTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class,
                    AbstractWriterTest.InMemoryTodoRepository.class))
            .withConfigurationResource("application.properties");

    @Inject
    DecryptionService decryptionService;

    @Inject
    EncryptionService encryptionService;

    @Inject
    DataSource dataSource;

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseRepository implements PassphraseRepository {

        @Override
        public Optional<Passphrase> findBy(final OwnedBy ownedBy) {
            return Optional.of(PassphraseSample.PASSPHRASE_1);
        }

        @Override
        public Passphrase get(final OwnedBy ownedBy) throws UnableToRetrievePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public List<RetrievedPassphrase> list(List<OwnedBy> multiples) throws UnableToRetrievePassphraseException {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public Passphrase store(final OwnedBy ownedBy, final Passphrase passphrase) throws PassphraseAlreadyExistsException {
            throw new IllegalStateException("Should not be called !");
        }

        @Override
        public Passphrase update(final OwnedBy ownedBy, final Passphrase passphrase) throws UnableToStorePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }
    }

    // docker kill $(docker ps -q)
    // docker rm $(docker ps -a -q)
    // psql -U quarkus quarkus
    // "\dn+" liste schemas
    // "\l" liste databases
    // "\c quarkus" le name est là
    // "\dt" lister les tables
    // "\dt todo_taking.*" lister les tables dans le schema todo_taking
    // "\df todo_taking.*" lister les procedure stockée dans le schema todo_taking
    // "\dx" lister les extensions
    // SELECT public.pgp_sym_encrypt('Hello world!','passphrase') AS searchByHash;
    @Test
    void shouldDecryptEncryptedValueFromPostgresUsingDecryptionService() throws DecryptionException {
        // Given
        final byte[] searchByHash;
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement encryptedPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT public.pgp_sym_encrypt(?,?) AS searchByHash
                             """
             )) {
            connection.setAutoCommit(false);
            encryptedPreparedStatement.setString(1, "Hello world!");
            encryptedPreparedStatement.setString(2, new String(PassphraseSample.PASSPHRASE_1.passphrase()));
            try (final ResultSet encryptedResultSet = encryptedPreparedStatement.executeQuery()) {
                encryptedResultSet.next();
                searchByHash = encryptedResultSet.getBytes(1);
            }
        } catch (final SQLException e) {
            throw new EventStoreException(e);
        }

        // When
        final Decrypted<byte[]> decrypted = decryptionService.decrypt(Encrypted.of(searchByHash), TodoAggregateRoot.OWNED_BY_USER_1);

        // Then
        assertAll(
                /*
pgp_sym_encrypt() implements the OpenPGP specification (RFC 4880), which requires the addition of random values (called salt and initialization vector, or IV) to each encryption.
These values ensure that:
- two identical messages searchByHash with the same key produce different results,
- it is impossible to deduce the content or repetition of a message from the ciphertext,
- and that the encryption remains semantically secure.
                 */
//                () -> assertThat(encryptedAsString).isEqualTo("\\xc30d0407030231654111a015268367d23d01657e8a31b08aad73346bc8cf7061cab608eb7a880e80bc967292b8699345cc86f08a89a1afe228c97c21429f9b77517730b056c4669c9a4caeabb147"),
                () -> assertThat(decrypted).isEqualTo(new Decrypted<>("Hello world!".getBytes(StandardCharsets.UTF_8)))
        );
    }

    @Test
    void shouldDecryptEncryptedValueFromDecryptionServiceUsingPostgres() throws EncryptionException {
        // Given
        final String givenToEncrypt = "Hello world!";

        // When
        final Encrypted<byte[]> searchByHash = encryptionService.encrypt(new ByteArrayInputStream(givenToEncrypt.getBytes(StandardCharsets.UTF_8)),
                PassphraseSample.PASSPHRASE_1, encryptedPayload -> {
                    try (final InputStream payload = encryptedPayload.payload()) {
                        return Encrypted.of(payload.readAllBytes());
                    }
                });

        byte[] decrypted;
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement encryptedPreparedStatement = connection.prepareStatement(
                     // language=sql
                     """
                             SELECT public.pgp_sym_decrypt_bytea(?, ?) AS decrypted
                             """
             )) {
            connection.setAutoCommit(false);
            encryptedPreparedStatement.setBytes(1, searchByHash.payload());
            encryptedPreparedStatement.setString(2, new String(PassphraseSample.PASSPHRASE_1.passphrase()));
            try (final ResultSet decryptedResultSet = encryptedPreparedStatement.executeQuery()) {
                decryptedResultSet.next();
                decrypted = decryptedResultSet.getBytes(1);
            }
        } catch (final SQLException e) {
            throw new EventStoreException(e);
        }

        // Then
        assertAll(
                () -> assertThat(decrypted).isEqualTo("Hello world!".getBytes(StandardCharsets.UTF_8))
        );
    }
}
