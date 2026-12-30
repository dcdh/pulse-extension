package com.damdamdeo.pulse.extension.core.query.permission;

import com.damdamdeo.pulse.extension.core.ViewId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class OrPermission<A extends Identifiable> implements CompositePermission<A> {

    private final List<Permission<A>> Permissions;

    @SafeVarargs
    public OrPermission(final Permission<A> first, final Permission<A>... others) {
        Objects.requireNonNull(first);
        Objects.requireNonNull(others);
        this.Permissions = new ArrayList<>(others.length + 1);
        Permissions.add(first);
        Permissions.addAll(List.of(others));
    }

    @Override
    public boolean allow(final ViewId<A> viewId, final PermissionExecutionContext permissionExecutionContext)
            throws QueryUseCaseException {
        Objects.requireNonNull(viewId);
        Objects.requireNonNull(permissionExecutionContext);
        for (final Permission<A> Permission : Permissions) {
            if (Permission.allow(viewId, permissionExecutionContext)) {
                return true;
            }
        }
        return false;
    }
}
