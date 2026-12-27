package com.damdamdeo.pulse.extension.it.infra.query;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.TodoView;
import com.damdamdeo.pulse.extension.core.query.MultipleResult;
import com.damdamdeo.pulse.extension.core.query.MultipleResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;
import com.damdamdeo.pulse.extension.it.domain.ListTodos;

import java.util.List;

public class FailingViewQueryUseCase implements MultipleResultQueryUseCase<TodoId, ListTodos, TodoView, MultipleResult<TodoId, TodoView>> {

    @Override
    public MultipleResult<TodoId, TodoView> execute(final ListTodos input) throws QueryUseCaseException {
        return new MultipleResult<>(List.of());
    }

    // By returning an empty list, we are telling the guard query that this query is not relevant for the current user
    @Override
    public List<Permission<TodoId>> permissions() {
        return List.of();
    }
}
