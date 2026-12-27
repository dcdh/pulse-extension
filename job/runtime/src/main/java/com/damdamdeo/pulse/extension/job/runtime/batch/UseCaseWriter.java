package com.damdamdeo.pulse.extension.job.runtime.batch;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.job.ExecutionContextOverloader;
import com.damdamdeo.pulse.extension.core.job.JobName;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import jakarta.batch.api.chunk.AbstractItemWriter;
import jakarta.batch.api.chunk.ItemWriter;
import jakarta.batch.runtime.context.JobContext;

import java.util.List;
import java.util.Objects;

public abstract class UseCaseWriter<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable, V extends View<K>>
        extends AbstractItemWriter implements ItemWriter {

    private final WriteUseCase<K, C, A, T, V> writeUseCase;
    private final JobContext jobContext;
    private final ExecutionContextOverloader executionContextOverloader;

    public UseCaseWriter(final WriteUseCase<K, C, A, T, V> writeUseCase,
                         final JobContext jobContext,
                         final ExecutionContextOverloader executionContextOverloader) {
        this.writeUseCase = Objects.requireNonNull(writeUseCase);
        this.jobContext = Objects.requireNonNull(jobContext);
        this.executionContextOverloader = Objects.requireNonNull(executionContextOverloader);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void writeItems(final List<Object> commands) throws Exception {
        Objects.requireNonNull(commands);
        final JobName jobName = new JobName(jobContext.getJobName());
        executionContextOverloader.overload(jobName);
        try {
            for (final Object command : commands) {
                writeUseCase.execute((C) command);
            }
        } finally {
            executionContextOverloader.clean(jobName);
        }
    }
}
