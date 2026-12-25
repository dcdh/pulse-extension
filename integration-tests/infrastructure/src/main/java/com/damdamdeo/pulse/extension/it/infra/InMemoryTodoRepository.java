package com.damdamdeo.pulse.extension.it.infra;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.query.TodoEntity;
import com.damdamdeo.pulse.extension.core.query.TodoRepository;
import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
@Unremovable
public class InMemoryTodoRepository implements TodoRepository {

    final Map<TodoId, TodoEntity> todos = new HashMap<>();

    @Override
    public void store(final TodoEntity todoEntity) {
        Objects.requireNonNull(todoEntity);
        this.todos.put(todoEntity.todoId(), todoEntity);
    }

    @Override
    public TodoEntity getByTodoId(final TodoId todoId) {
        return todos.get(todoId);
    }

    @Override
    public Collection<TodoEntity> findAll() {
        return todos.values();
    }
}
