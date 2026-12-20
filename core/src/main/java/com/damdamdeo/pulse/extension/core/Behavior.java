package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.event.Event;
import com.damdamdeo.pulse.extension.core.event.EventAppender;
import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record Behavior<K extends AggregateId, T extends Checkable>(
        CheckableProvider<T> checkableProvider,
        Map<Class<? extends Command<K>>, CommandHandler<K, T, Command<K>>> commandHandlers,
        Map<Class<? extends Event<K>>, EventHandler<K, Event<K>>> eventHandlers) {

    public Behavior(final CheckableProvider<T> checkableProvider,
                    final Map<Class<? extends Command<K>>, CommandHandler<K, T, Command<K>>> commandHandlers,
                    final Map<Class<? extends Event<K>>, EventHandler<K, Event<K>>> eventHandlers) {
        this.checkableProvider = Objects.requireNonNull(checkableProvider);
        this.commandHandlers = Objects.requireNonNull(commandHandlers);
        this.eventHandlers = Objects.requireNonNull(eventHandlers);
    }

    @Override
    public Map<Class<? extends Command<K>>, CommandHandler<K, T, Command<K>>> commandHandlers() {
        return Collections.unmodifiableMap(commandHandlers);
    }

    @Override
    public Map<Class<? extends Event<K>>, EventHandler<K, Event<K>>> eventHandlers() {
        return Collections.unmodifiableMap(eventHandlers);
    }

    public static <K extends AggregateId, T extends Checkable> BehaviorBuilder<K, T> newBuilder() {
        return new BehaviorBuilder<>();
    }

    public static class BehaviorBuilder<K extends AggregateId, T extends Checkable> {

        private final Map<Class<? extends Command<K>>, CommandHandler<K, T, Command<K>>> commandHandlers = new HashMap<>();
        private final Map<Class<? extends Event<K>>, EventHandler<K, Event<K>>> eventHandlers = new HashMap<>();
        private CheckableProvider<T> checkableProvider;

        public BehaviorBuilder<K, T> withCheckableProvider(final CheckableProvider<T> checkableProvider) {
            this.checkableProvider = Objects.requireNonNull(checkableProvider);
            return this;
        }

        public <C extends Command<K>> BehaviorBuilder<K, T> addCommandHandler(final Class<C> command, final CommandHandler<K, T, C> commandHandler) {
            Objects.requireNonNull(command);
            Objects.requireNonNull(commandHandler);
            this.commandHandlers.put(command, new CommandHandler<K, T, Command<K>>() {

                @Override
                public void handle(final Command<K> value,
                                   final ExecutionContext executionContext,
                                   final EventAppender<K> eventAppender) {
                    Objects.requireNonNull(executionContext);
                    Objects.requireNonNull(eventAppender);
                    Objects.requireNonNull(commandHandler);
                    commandHandler.handle(command.cast(value), executionContext, eventAppender);
                }

                @Override
                public Checker<T> checker() {
                    return commandHandler.checker();
                }
            });
            return this;
        }

        public <E extends Event<K>> BehaviorBuilder<K, T> addEventHandler(final Class<E> event, final EventHandler<K, E> eventHandler) {
            Objects.requireNonNull(event);
            Objects.requireNonNull(eventHandler);
            this.eventHandlers.put(event, (value, executedBy) -> eventHandler.on(event.cast(value), executedBy));
            return this;
        }

        public Behavior<K, T> build() {
            return new Behavior<>(checkableProvider, commandHandlers, eventHandlers);
        }
    }
}
