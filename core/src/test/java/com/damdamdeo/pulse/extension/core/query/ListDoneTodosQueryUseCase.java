package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.TodoView;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.job.JobName;
import com.damdamdeo.pulse.extension.core.pagination.Page;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;
import com.damdamdeo.pulse.extension.core.query.permission.ExecutedBySpecificJob;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;

import java.util.List;
import java.util.Objects;

public class ListDoneTodosQueryUseCase implements PaginatedResultQueryUseCase<TodoId, ListDoneTodos, TodoView, MultiplePageableResult<TodoId, TodoView>> {

    private final TodoRepository todoRepository;
    private final ExecutionContextProvider executionContextProvider;

    public ListDoneTodosQueryUseCase(final TodoRepository todoRepository, final ExecutionContextProvider executionContextProvider) {
        this.todoRepository = Objects.requireNonNull(todoRepository);
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
    }

    @Override
    public MultiplePageableResult<TodoId, TodoView> execute(final ListDoneTodos input, final Pagination pagination) throws QueryUseCaseException {
        Objects.requireNonNull(input);
        Objects.requireNonNull(pagination);
        final ExecutionContext executionContext = executionContextProvider.provide();
        final List<TodoView> doneTodos = todoRepository.findAll().stream()
                .filter(todo -> todo.status().equals(Status.DONE))
                .map(todoEntity -> TodoView.newBuilder().with(todoEntity).build(executionContext))
                .toList();
        return new MultiplePageableResult<>(new Page<>(doneTodos, pagination, 1L));
    }

    @Override
    public List<Permission<TodoId>> permissions() {
        return List.of(
                new ExecutedBySpecificJob<>(new JobName("ArchiveTodoSimpleScheduledJob")),
                new ExecutedBySpecificJob<>(new JobName("archiveTodosJob")));
    }
}
