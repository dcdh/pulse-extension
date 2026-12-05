package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.event.NewTodoCreated;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.query.ListDoneTodosQueryUseCase;
import com.damdamdeo.pulse.extension.query.runtime.ownedby.CachedOwnedByProvider;
import com.damdamdeo.pulse.extension.query.runtime.ownedby.JdbcPostgresOwnedByProvider;
import com.damdamdeo.pulse.extension.query.runtime.ownedby.UnableToProvideOwnedByException;
import com.damdamdeo.pulse.extension.query.runtime.ownedby.UnknownOwnedBy;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.narayana.jta.QuarkusTransactionException;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import jakarta.transaction.TransactionManager;
import org.assertj.core.api.AbstractThrowableAssert;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.postgresql.util.PSQLException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JdbcPostgresOwnedByProviderTest {

    public static ExecutedBy BOB = new ExecutedBy.EndUser(new Username("bob@mail.com"));

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(StubPassphraseProvider.class,
                    EventTestRepository.class))
            .overrideConfigKey("quarkus.arc.exclude-types", CachedOwnedByProvider.class.getName() + "," + ListDoneTodosQueryUseCase.class.getName())
            .withConfigurationResource("application.properties");

    @Inject
    EventTestRepository eventTestRepository;

    @Inject
    JdbcPostgresOwnedByProvider jdbcPostgresOwnedByProvider;

    @Inject
    TransactionManager transactionManager;

    @Inject
    DataSource dataSource;

    @Test
    @Order(1)
    void shouldReturnOwnedByByAggregateId() throws UnableToProvideOwnedByException {
        // Given
        {
            final TodoAggregateRoot todo = new TodoAggregateRoot(
                    TodoId.USER_1_TODO_1,
                    new Description("IMPORTANT: pulse extension development"),
                    Status.IN_PROGRESS,
                    true, Owner.USER_1);
            eventTestRepository.insert(
                    new NewTodoCreated("IMPORTANT: pulse extension development", Owner.USER_1),
                    todo,
                    todo.ownedBy(),
                    BOB);
        }

        // When
        final OwnedBy byAggregateId = jdbcPostgresOwnedByProvider.getByAggregateId(TodoId.USER_1_TODO_1);

        // Then
        assertThat(byAggregateId).isEqualTo(TodoAggregateRoot.OWNED_BY_USER_1);
    }

    @Test
    @Order(2)
    void shouldThrowUnknownOwnedByWhenAggregateIdDoesNotExists() {
        // Given

        // When && Then
        assertThatThrownBy(() -> jdbcPostgresOwnedByProvider.getByAggregateId(TodoId.USER_2_TODO_1))
                .isExactlyInstanceOf(UnableToProvideOwnedByException.class)
                .cause()
                .isExactlyInstanceOf(UnknownOwnedBy.class);
    }

    @Test
    @Order(3)
    void shouldRollbackTransactionOnPostgresSQLException() {
        // Given
        final List<Integer> status = new ArrayList<>();
        final AtomicReference<AbstractThrowableAssert<?, ?>> expectedException = new AtomicReference<>();

        // When
        assertThatThrownBy(() -> QuarkusTransaction.requiringNew().call(() -> {
            status.add(transactionManager.getStatus());
            expectedException.set(assertThatThrownBy(() ->
                    QuarkusTransaction.joiningExisting().call(() -> {
                        jdbcPostgresOwnedByProvider.getByAggregateId(TodoId.USER_1_TODO_1);
                        status.add(transactionManager.getStatus());

                        try (final Connection c = dataSource.getConnection()) {
                            c.createStatement().execute("SELECT pg_terminate_backend(pg_backend_pid())");
                        } catch (final SQLException e) {
                            // do nothing
                        }
                        jdbcPostgresOwnedByProvider.getByAggregateId(TodoId.USER_1_TODO_1);
                        throw new IllegalStateException("Should not reach this point");
                    })
            ));
            status.add(transactionManager.getStatus());
            return null;
        }));

        // Then
        // verify DB is empty (rollback happened)
        assertAll(
                () -> expectedException.get().isExactlyInstanceOf(QuarkusTransactionException.class)
                        .cause()
                        .isExactlyInstanceOf(UnableToProvideOwnedByException.class)
                        .cause()
                        .isExactlyInstanceOf(PSQLException.class),
                () -> assertThat(status).containsExactly(jakarta.transaction.Status.STATUS_ACTIVE, jakarta.transaction.Status.STATUS_ACTIVE, jakarta.transaction.Status.STATUS_MARKED_ROLLBACK));
    }
}
