package com.damdamdeo.pulse.extension.job.simple;

import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.TodoView;
import com.damdamdeo.pulse.extension.core.command.ArchiveTodo;
import com.damdamdeo.pulse.extension.core.job.*;
import com.damdamdeo.pulse.extension.core.query.ListDoneTodos;
import com.damdamdeo.pulse.extension.core.query.MultiplePageableResult;
import com.damdamdeo.pulse.extension.core.query.PaginatedResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.TodoProjection;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class ArchiveTodoSimpleScheduledJob extends SimpleScheduledJob<TodoId, ListDoneTodos, TodoProjection,
        MultiplePageableResult<TodoId, TodoProjection>, ArchiveTodo, TodoAggregateRoot, TodoCheckable, TodoView> {

    public static final String JOB_NAME = ArchiveTodoSimpleScheduledJob.class.getSimpleName();

    private static Logger LOGGER = LoggerFactory.getLogger(ArchiveTodoSimpleScheduledJob.class);

    protected ArchiveTodoSimpleScheduledJob(
            final JobUnblockingLockManager jobUnblockingLockManager,
            final ExecutionContextOverloader executionContextOverloader,
            final PaginatedResultQueryUseCase<TodoId, ListDoneTodos, TodoProjection, MultiplePageableResult<TodoId, TodoProjection>> queryUseCase,
            final WriteUseCase<TodoId, ArchiveTodo, TodoAggregateRoot, TodoCheckable, TodoView> writeUseCase) {
        super(jobUnblockingLockManager, executionContextOverloader, queryUseCase, writeUseCase);
    }

    @Override
    protected ListDoneTodos input() {
        return new ListDoneTodos();
    }

    @Override
    protected ArchiveTodo process(final TodoProjection projection) {
        Objects.requireNonNull(projection);
        LOGGER.info("Processing {}", projection.id());
        return new ArchiveTodo(projection.id().linkTo());
    }

    @Override
    protected ChunkSize chunkSize() {
        return new ChunkSize(10);
    }

    @Override
    public Cron cron() {
        return new Cron("*/5 * * * * ?");
    }

}
