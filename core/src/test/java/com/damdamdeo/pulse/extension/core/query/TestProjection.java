package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.UserCheckable;
import com.damdamdeo.pulse.extension.core.UserId;
import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.List;

public record TestProjection(UserId userId) implements Projection<UserId, UserCheckable> {

    @Override
    public ProjectionId<UserId> id() {
        return ProjectionId.from(userId);
    }

    @Override
    public List<Checker<UserCheckable>> checkers() {
        return List.of();
    }

    @Override
    public UserCheckable checkable() {
        return null;
    }
}
