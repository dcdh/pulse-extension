package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.connecteduser.Username;

import java.util.Objects;

public record UserCheckable(UserId userId, Username username) implements Checkable {

    public UserCheckable {
        Objects.requireNonNull(userId);
        Objects.requireNonNull(username);
    }

    public static UserCheckable from(final UserAggregateRoot user) {
        return new UserCheckable(user.id(), user.username());
    }
}
