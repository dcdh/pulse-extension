package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class AndPermission<A extends AggregateId> implements CompositePermission<A> {

    private final List<Permission<A>> Permissions;

    @SafeVarargs
    public AndPermission(final Permission<A> first, final Permission<A>... others) {
        Objects.requireNonNull(first);
        Objects.requireNonNull(others);
        this.Permissions = new ArrayList<>(others.length + 1);
        Permissions.add(first);
        Permissions.addAll(List.of(others));
    }

    @Override
    public boolean allow(final ProjectionId<A> projectionId, final PermissionExecutionContext permissionExecutionContext)
            throws QueryUseCaseException {
        Objects.requireNonNull(projectionId);
        Objects.requireNonNull(permissionExecutionContext);
        for (final Permission<A> Permission : Permissions) {
            if (!Permission.allow(projectionId, permissionExecutionContext)) {
                return false;
            }
        }
        return true;
    }
}
