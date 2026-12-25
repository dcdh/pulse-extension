package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.TodoId;

import java.util.Collection;

public interface TodoRepository {

    void store(TodoEntity todoEntity);

    TodoEntity getByTodoId(TodoId todoId);

    Collection<TodoEntity> findAll();
}
