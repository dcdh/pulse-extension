package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.OwnerQuery;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;

import java.util.Objects;

public final class IsOwnerPermission extends SpecificQuery<TodoId> {

    private final UserId userId;
    private final OwnerQuery ownerQuery;

    public IsOwnerPermission(final UserId userId, final OwnerQuery ownerQuery) {
        this.userId = Objects.requireNonNull(userId);
        this.ownerQuery = Objects.requireNonNull(ownerQuery);
    }

    @Override
    public boolean allow(final ProjectionId<TodoId> projectionId, final PermissionExecutionContext permissionExecutionContext)
            throws QueryUseCaseException {
        Objects.requireNonNull(projectionId);
        Objects.requireNonNull(permissionExecutionContext);
        return ownerQuery.getByTodoId(projectionId.linkTo()).id().equals(userId);
    }
}
