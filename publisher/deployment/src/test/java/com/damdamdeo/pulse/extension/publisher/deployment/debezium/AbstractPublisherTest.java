package com.damdamdeo.pulse.extension.publisher.deployment.debezium;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.encryption.*;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.query.TodoEntity;
import com.damdamdeo.pulse.extension.core.query.TodoRepository;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractPublisherTest {

    @ApplicationScoped
    @Unremovable
    public static class InMemoryTodoRepository implements TodoRepository {

        private final Map<TodoId, TodoEntity> todos = new ConcurrentHashMap<>();

        @Override
        public void store(final TodoEntity entity) {
            todos.put(entity.todoId(), entity);
        }

        @Override
        public TodoEntity getByTodoId(final TodoId todoId) {
            return todos.get(todoId);
        }

        @Override
        public Collection<TodoEntity> findAll() {
            return List.copyOf(todos.values());
        }
    }

    @ApplicationScoped
    @Priority(1)
    @Alternative
    static class StubPassphraseRepository implements PassphraseRepository {

        @Override
        public Optional<Passphrase> findBy(final OwnedBy ownedBy) {
            throw new IllegalStateException("Should not be called !");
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
}
