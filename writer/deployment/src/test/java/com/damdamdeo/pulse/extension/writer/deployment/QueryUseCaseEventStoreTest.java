package com.damdamdeo.pulse.extension.writer.deployment;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.event.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubBackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.writer.deployment.domainusecase.StubExecutedByResolver;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class QueryUseCaseEventStoreTest {

    private static ExecutedBy BOB = new ExecutedBy.EndUser(new Username("bob@mail.com"));

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            // classes.add(GuardDomainUseCase.class);
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(
                    StubBackendUserVisibilityRolesProvider.class, StubExecutedByResolver.class,
                    AbstractWriterTest.InMemoryTodoRepository.class))
            .withConfigurationResource("application.properties");

    @Inject
    EventRepository<TodoAggregateRoot, TodoCheckable, TodoId> todoEventRepository;

    @Inject
    QueryEventStore<TodoAggregateRoot, TodoCheckable, TodoId> queryEventStore;

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseProvider implements PassphraseProvider {

        @Override
        public Passphrase provide(final OwnedBy ownedBy) {
            return PassphraseSample.PASSPHRASE_1;
        }

        @Override
        public Passphrase ban(final OwnedBy ownedBy) throws UnableToBanPassphraseException {
            throw new IllegalStateException("Should not be called");
        }
    }

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseRepository implements PassphraseRepository {

        @Override
        public Optional<Passphrase> findBy(OwnedBy ownedBy) {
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
            throw new IllegalStateException("Should not be calld !");
        }

        @Override
        public Passphrase update(final OwnedBy ownedBy, final Passphrase passphrase) throws UnableToStorePassphraseException, UnknownPassphraseException {
            throw new IllegalStateException("Should not be called");
        }
    }

    @Test
    void shouldFindByIdReturnAggregateWhenExists() {
        // Given
        final TodoId givenTodoId = TodoId.USER_1_TODO_10;
        final List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        givenTodoId,
                        new Description("lorem ipsum"),
                        Status.IN_PROGRESS,
                        false, Owner.USER_1
                ), BOB);

        // When
        final Optional<TodoAggregateRoot> byId = queryEventStore.findById(givenTodoId);

        // Then
        assertThat(byId).isEqualTo(Optional.of(new TodoAggregateRoot(
                givenTodoId,
                new Description("lorem ipsum"),
                Status.IN_PROGRESS,
                false, Owner.USER_1
        )));
    }

    @Test
    void shouldFindByIdReturnEmptyWhenAggregateDoesNotExist() {
        // Given
        final TodoId givenTodoId = TodoId.USER_1_TODO_11;

        // When
        final Optional<TodoAggregateRoot> byId = queryEventStore.findById(givenTodoId);

        // Then
        assertThat(byId).isEqualTo(Optional.empty());
    }

    @Test
    void shouldFindByIdAndVersionReturnEmptyOnUnknownVersion() {
        // Given
        final TodoId givenTodoId = TodoId.USER_1_TODO_12;
        final AggregateVersion aggregateVersion = new AggregateVersion(1);

        // When
        final Optional<TodoAggregateRoot> byIdAndVersion = queryEventStore.findByIdAndVersion(givenTodoId, aggregateVersion);

        // Then
        assertThat(byIdAndVersion).isEqualTo(Optional.empty());
    }

    @Test
    void shouldFindByIdAndVersionUseAggregateRootTable() {
        // Given
        final TodoId givenTodoId = TodoId.USER_1_TODO_13;
        final AggregateVersion aggregateVersion = new AggregateVersion(1);
        final List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        givenTodoId,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), BOB);

        // When
        final Optional<TodoAggregateRoot> byIdAndVersion = queryEventStore.findByIdAndVersion(givenTodoId, aggregateVersion);

        // Then
        assertThat(byIdAndVersion).isEqualTo(Optional.of(
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_13,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                )
        ));
    }

    @Test
    void shouldFindByIdAndVersionUseEventsTableWhenBelowLatestVersion() {
        // Given
        final TodoId givenTodoId = TodoId.USER_1_TODO_14;
        final AggregateVersion aggregateVersion = new AggregateVersion(0);
        final List<VersionizedEvent<TodoId>> givenTodoEvents = List.of(
                new VersionizedEvent<>(new AggregateVersion(0),
                        new ExecutedByEvent<>(new NewTodoCreated("lorem ipsum", Owner.USER_1), ExecutedBy.NotAvailable.INSTANCE)),
                new VersionizedEvent<>(new AggregateVersion(1),
                        new ExecutedByEvent<>(new TodoMarkedAsDone(), ExecutedBy.NotAvailable.INSTANCE)));
        todoEventRepository.save(givenTodoEvents,
                new TodoAggregateRoot(
                        givenTodoId,
                        new Description("lorem ipsum"),
                        Status.DONE,
                        false, Owner.USER_1
                ), BOB);

        // When
        final Optional<TodoAggregateRoot> byIdAndVersion = queryEventStore.findByIdAndVersion(givenTodoId, aggregateVersion);


        // Then
        assertThat(byIdAndVersion).isEqualTo(Optional.of(
                new TodoAggregateRoot(
                        TodoId.USER_1_TODO_14,
                        new Description("lorem ipsum"),
                        Status.IN_PROGRESS,
                        false, Owner.USER_1
                )
        ));
    }
}
