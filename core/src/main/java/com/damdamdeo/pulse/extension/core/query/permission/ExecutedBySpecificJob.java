package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.job.JobName;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;

import java.util.Objects;
import java.util.logging.Logger;

public record ExecutedBySpecificJob<A extends Identifiable>(JobName jobName) implements CompositePermission<A> {

    static final Logger LOGGER = Logger.getLogger(ExecutedBySpecificJob.class.getName());

    public ExecutedBySpecificJob {
        Objects.requireNonNull(jobName);
    }

    @Override
    public boolean allow(final ViewId<A> viewId, final PermissionExecutionContext permissionExecutionContext) throws QueryUseCaseException {
        Objects.requireNonNull(viewId);
        Objects.requireNonNull(permissionExecutionContext);
        final ExecutionContext executionContext = permissionExecutionContext.executionContextProvider().provide();
        final boolean allow = executionContext.executedBy().equals(new ExecutedBy.Job(jobName));
        if (!allow) {
            LOGGER.warning(String.format("Job %s is not allowed to access view %s", jobName.name(),
                    viewId.id()));
        }
        return allow;
    }
}
