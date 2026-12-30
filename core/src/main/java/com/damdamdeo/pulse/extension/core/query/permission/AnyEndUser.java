package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;

import java.util.Objects;

public final class AnyEndUser<A extends Identifiable> implements CompositePermission<A> {

    @Override
    public boolean allow(final ViewId<A> viewId, final PermissionExecutionContext permissionExecutionContext)
            throws QueryUseCaseException {
        Objects.requireNonNull(viewId);
        Objects.requireNonNull(permissionExecutionContext);
        return permissionExecutionContext.isEndUser();
    }
}
