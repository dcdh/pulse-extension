package com.damdamdeo.pulse.extension.job.jberet;

import com.damdamdeo.pulse.extension.core.Todo;
import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.command.ArchiveTodo;
import com.damdamdeo.pulse.extension.core.job.ExecutionContextOverloader;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.job.runtime.batch.UseCaseWriter;
import jakarta.batch.runtime.context.JobContext;

public class ArchiveTodoWriteUseCaseWriter extends UseCaseWriter<TodoId, ArchiveTodo, TodoAggregateRoot, TodoCheckable, Todo> {

    protected ArchiveTodoWriteUseCaseWriter(final WriteUseCase<TodoId, ArchiveTodo, TodoAggregateRoot, TodoCheckable, Todo> writeUseCase,
                                            final JobContext jobContext,
                                            final ExecutionContextOverloader executionContextOverloader) {
        super(writeUseCase, jobContext, executionContextOverloader);
    }
}
