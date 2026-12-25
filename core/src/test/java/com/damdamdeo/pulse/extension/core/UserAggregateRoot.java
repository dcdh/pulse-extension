package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.command.RegisterUser;
import com.damdamdeo.pulse.extension.core.command.UserUpdateUsername;
import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.event.EventAppender;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.event.UserRegistered;
import com.damdamdeo.pulse.extension.core.event.UsernameUpdated;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;

import java.util.List;
import java.util.Objects;

public class UserAggregateRoot extends AggregateRoot<UserId, UserCheckable> implements User {

    private Username username;

    public UserAggregateRoot(final UserId id) {
        super(id);
    }

    public UserAggregateRoot(final UserId id, final Username username) {
        super(id);
        this.username = Objects.requireNonNull(username);
    }

    @Override
    public Behavior<UserId, UserCheckable> behavior(final Behavior.BehaviorBuilder<UserId, UserCheckable> behaviorBuilder) {
        return behaviorBuilder.withCheckableProvider(new CheckableProvider<UserCheckable>() {

                    @Override
                    public UserCheckable provide() {
                        return UserCheckable.from(UserAggregateRoot.this);
                    }
                })
                .addCommandHandler(RegisterUser.class, new CommandHandler<UserId, UserCheckable, RegisterUser>() {

                    @Override
                    public void handle(final RegisterUser command, final ExecutionContext executionContext, final EventAppender<UserId> eventAppender) {
                        eventAppender.append(new UserRegistered(executionContext.executedBy().username()));
                    }
                })
                .addCommandHandler(UserUpdateUsername.class, new CommandHandler<UserId, UserCheckable, UserUpdateUsername>() {

                    @Override
                    public void handle(final UserUpdateUsername command, final ExecutionContext executionContext, final EventAppender<UserId> eventAppender) {
                        eventAppender.append(new UsernameUpdated(executionContext.executedBy().username()));
                    }
                })
                .addEventHandler(UserRegistered.class, new EventHandler<UserId, UserRegistered>() {

                    @Override
                    public void on(final UserRegistered event, final ExecutedBy executedBy) {
                        username = event.username();
                    }
                })
                .addEventHandler(UsernameUpdated.class, new EventHandler<UserId, UsernameUpdated>() {

                    @Override
                    public void on(final UsernameUpdated event, final ExecutedBy executedBy) {
                        username = event.username();
                    }
                })
                .build();
    }

    @Override
    public Username username() {
        return username;
    }

    @Override
    public BelongsTo belongsTo() {
        return BelongsTo.himself(this);
    }

    @Override
    public OwnedBy ownedBy() {
        return OwnedBy.himself(this);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                '}';
    }

    @Override
    public List<String> actions() {
        return List.of();
    }
}
