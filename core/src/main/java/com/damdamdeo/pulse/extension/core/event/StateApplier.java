package com.damdamdeo.pulse.extension.core.event;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandException;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class StateApplier<K extends AggregateId, A extends AggregateRoot<K, T>, T extends Checkable> implements EventAppender<K> {

    private final A aggregate;
    private final List<VersionizedEvent<K>> newEvents;
    private final ExecutionContextProvider executionContextProvider;
    private AggregateVersion aggregateVersion;
    private final Behavior<K, T> behavior;

    public StateApplier(final AggregateRootInstanceCreator aggregateRootInstanceCreator,
                        final ExecutionContextProvider executionContextProvider,
                        final List<ExecutedByEvent<K>> events,
                        final Class<A> aggregateRootClass,
                        final Class<K> aggregateIdClass,
                        final K aggregateId) {
        Objects.requireNonNull(aggregateRootInstanceCreator);
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
        Objects.requireNonNull(events);
        Objects.requireNonNull(aggregateRootClass);
        Objects.requireNonNull(aggregateIdClass);
        Objects.requireNonNull(aggregateId);
        this.aggregate = aggregateRootInstanceCreator.create(aggregateRootClass, aggregateIdClass, aggregateId);
        this.behavior = this.aggregate.behavior(Behavior.newBuilder());
        events.forEach(this::apply);
        this.newEvents = new ArrayList<>();
        this.aggregateVersion = new AggregateVersion(events.size());
    }

    @Override
    public void append(final Event<K> event) {
        Objects.requireNonNull(event);
        final ExecutedByEvent<K> executedByEvent = new ExecutedByEvent<>(
                event, executionContextProvider.provide().executedBy());
        apply(executedByEvent);
        this.newEvents.add(new VersionizedEvent<>(this.aggregateVersion, executedByEvent));
        this.aggregateVersion = this.aggregateVersion.increment();
    }

    public A executeCommand(final Command<K> command, final ExecutionContext executionContext) throws CommandException {
        Objects.requireNonNull(command);
        Objects.requireNonNull(executionContext);
        final CommandHandler<K, T, Command<K>> commandHandler = this.behavior.commandHandlers().get(command.getClass());
        try {
            if (commandHandler == null) {
                throw new CommandHandlerNotFoundException();
            } else {
                if (commandHandler.checker() != null) {
                    final CheckableProvider<T> checkableProvider = behavior.checkableProvider();
                    Objects.requireNonNull(checkableProvider);
                    commandHandler.checker().check(checkableProvider.provide(), executionContext);
                }
                commandHandler.handle(command, executionContext, this);
            }
            return this.aggregate;
        } catch (final Exception exception) {
            throw new CommandException(exception);
        }
    }

    private void apply(final ExecutedByEvent<K> executedByEvent) throws EventHandlerNotFoundException {
        Objects.requireNonNull(executedByEvent);
        final Event<K> event = executedByEvent.event();
        final EventHandler<K, Event<K>> eventHandler = this.behavior.eventHandlers().get(event.getClass());
        if (eventHandler == null) {
            throw new EventHandlerNotFoundException();
        } else {
            eventHandler.on(event, executedByEvent.executedBy());
        }
    }

    A aggregate() {
        return aggregate;
    }

    public List<String> availableActions(final ExecutionContext executionContext) {
        Objects.requireNonNull(behavior);
        Objects.requireNonNull(executionContext);
        return behavior.commandHandlers().values().stream()
                .filter(commandHandler -> commandHandler.checker() != null)
                .filter(commandHandler -> {
                    final CheckableProvider<T> checkableProvider = behavior.checkableProvider();
                    Objects.requireNonNull(checkableProvider);
                    return commandHandler.checker().isSatisfiedBy(checkableProvider.provide(), executionContext);
                })
                .map(commandHandler -> commandHandler.checker().name())
                .toList();
    }

    public List<VersionizedEvent<K>> getNewEvents() {
        return Collections.unmodifiableList(newEvents);
    }
}
