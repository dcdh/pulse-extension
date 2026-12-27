package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.connecteduser.Username;

import java.util.List;
import java.util.Objects;

public record UserView(UserId userId, Username username, List<String> actions) implements View<UserId> {

    public UserView {
        Objects.requireNonNull(userId);
        Objects.requireNonNull(username);
        Objects.requireNonNull(actions);
    }

    @Override
    public ViewId<UserId> id() {
        return ViewId.from(userId);
    }

    public UserId userId() {
        return userId;
    }

    public Username username() {
        return username;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public static class Builder {

        private User user;

        public Builder with(final User user) {
            this.user = Objects.requireNonNull(user);
            return this;
        }

        public UserView build() {
            Objects.requireNonNull(user);
            return new UserView(user.userId(), user.username(), List.of());
        }
    }
}
