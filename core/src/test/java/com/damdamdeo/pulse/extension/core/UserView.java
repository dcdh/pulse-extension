package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.connecteduser.Username;

import java.util.List;
import java.util.Objects;

public record UserView(User user, List<String> actions) implements View<UserId>, User {

    public UserView {
        Objects.requireNonNull(user);
        Objects.requireNonNull(actions);
    }

    @Override
    public ViewId<UserId> id() {
        return ViewId.from(user.userId());
    }

    @Override
    public UserId userId() {
        return user.userId();
    }

    @Override
    public Username username() {
        return user.username();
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
            return new UserView(user, List.of());
        }
    }
}
