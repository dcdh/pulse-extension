package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.permission.UserValidity;

import java.util.Objects;

public final class IsUserValidePermission extends SpecificQuery<TodoId> {

    private final UserId userId;
    private final UserValidity userValidity;

    public IsUserValidePermission(final UserId userId, final UserValidity userValidity) {
        this.userId = Objects.requireNonNull(userId);
        this.userValidity = Objects.requireNonNull(userValidity);
    }

    @Override
    public boolean allow(final ProjectionId<TodoId> projectionId, final PermissionExecutionContext permissionExecutionContext) throws QueryUseCaseException {
        Objects.requireNonNull(projectionId);
        Objects.requireNonNull(permissionExecutionContext);
        return userValidity.isValid(userId);
    }
}
