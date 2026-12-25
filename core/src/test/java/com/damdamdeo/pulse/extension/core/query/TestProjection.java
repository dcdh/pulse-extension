package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.UserId;

import java.util.List;

public record TestProjection(UserId userId) implements Projection<UserId> {

    @Override
    public ProjectionId<UserId> id() {
        return ProjectionId.from(userId);
    }

    @Override
    public List<String> actions() {
        return List.of();
    }
}
