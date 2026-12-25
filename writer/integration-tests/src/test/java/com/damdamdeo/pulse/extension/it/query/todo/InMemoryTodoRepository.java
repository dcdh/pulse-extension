package com.damdamdeo.pulse.extension.it.query.todo;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.query.TodoEntity;
import com.damdamdeo.pulse.extension.core.query.TodoRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Supports the projection listeners discovered in the pulse-core test fixtures.
@ApplicationScoped
public class InMemoryTodoRepository implements TodoRepository {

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
