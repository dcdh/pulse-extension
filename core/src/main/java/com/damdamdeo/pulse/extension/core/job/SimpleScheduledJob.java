package com.damdamdeo.pulse.extension.core.job;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

public abstract class SimpleScheduledJob<K extends AggregateId, I extends Input, P extends Projection<K>, R extends MultiplePageableResult<K, P>,
        C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable, V extends View> {

    final Logger LOGGER = Logger.getLogger(this.getClass().getName());

    private final JobUnblockingLockManager jobUnblockingLockManager;
    private final ExecutionContextOverloader executionContextOverloader;
    private final PaginatedResultQueryUseCase<K, I, P, R> queryUseCase;
    private final WriteUseCase<K, C, A, T, V> writeUseCase;

    protected SimpleScheduledJob(final JobUnblockingLockManager jobUnblockingLockManager,
                                 final ExecutionContextOverloader executionContextOverloader,
                                 final PaginatedResultQueryUseCase<K, I, P, R> queryUseCase,
                                 final WriteUseCase<K, C, A, T, V> writeUseCase) {
        this.jobUnblockingLockManager = Objects.requireNonNull(jobUnblockingLockManager);
        this.executionContextOverloader = Objects.requireNonNull(executionContextOverloader);
        this.queryUseCase = Objects.requireNonNull(queryUseCase);
        this.writeUseCase = Objects.requireNonNull(writeUseCase);
    }

    public final void execute() throws JobExecutionException {
        final JobName jobName = jobName();
        try {
            jobUnblockingLockManager.executeWithUnblockingLock(jobName,
                    () -> {
                        try {
                            LOGGER.info("Starting job %s".formatted(jobName));
                            final Set<ProjectionId<K>> firstPageExecution = new HashSet<>();
                            final Set<ProjectionId<K>> secondPageExecution = new HashSet<>();
                            executionContextOverloader.overload(jobName);
                            IncrementStrategy incrementStrategy = IncrementStrategy.UNKNOWN;
                            boolean hasMore = true;
                            int currentPage = 0;
                            do {
                                final Pagination pagination = new Pagination(currentPage, chunkSize().size());
                                final R executed = queryUseCase.execute(input(), pagination);
                                if (!pagination.loadAll()) {
                                    if (currentPage == 0 && firstPageExecution.isEmpty()) {
                                        firstPageExecution.addAll(executed.projectionIds());
                                    } else if (currentPage == 0) {
                                        secondPageExecution.addAll(executed.projectionIds());
                                        if (Collections.disjoint(firstPageExecution, secondPageExecution)) {
                                            // two runs at page 0 do not return the same dataset, so pagination needs to be kept at 0 to process all the dataset until reaching the end
                                            incrementStrategy = IncrementStrategy.KEEP_ZERO_PAGINATION;
                                        } else {
                                            // two runs at page 0 return the same dataset by aggregate identifier, so pagination needs to be incremented to avoid processing the same dataset twice
                                            incrementStrategy = IncrementStrategy.INCREMENT_PAGINATION;
                                            continue;// avoid processing the dataset twice
                                        }
                                    }
                                }
                                currentPage = switch (incrementStrategy) {
                                    case UNKNOWN, KEEP_ZERO_PAGINATION -> 0;
                                    case INCREMENT_PAGINATION -> currentPage + 1;
                                };
                                for (final P projection : executed.projections()) {
                                    final C command = process(projection);
                                    try {
                                        writeUseCase.execute(command);
                                    } catch (final WriteUseCaseException exception) {
                                        if (exception.isBusinessFailure()) {
                                            LOGGER.warning("Job %s fail to process domain use case with business failure - continue to process other commands".formatted(jobName));
                                        }
                                        throw new JobExecutionException(exception);
                                    }
                                }
                                hasMore = executed.hasNext();
                            } while (hasMore);
                            LOGGER.info("Job %s finished".formatted(jobName));
                        } catch (final QueryUseCaseException exception) {
                            throw new JobExecutionException(exception);
                        } finally {
                            executionContextOverloader.clean(jobName);
                        }
                    });
        } catch (final JobLockingException exception) {
            throw new JobExecutionException(exception);
        }
    }

    protected abstract I input();

    protected abstract C process(P projection);

    protected abstract ChunkSize chunkSize();

    public abstract Cron cron();

    public JobName jobName() {
        return new JobName(this.getClass().getSimpleName());
    }
}
