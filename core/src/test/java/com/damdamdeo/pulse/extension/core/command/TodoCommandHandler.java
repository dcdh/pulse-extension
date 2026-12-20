package com.damdamdeo.pulse.extension.core.command;

import com.damdamdeo.pulse.extension.core.AggregateIdGenerator;
import com.damdamdeo.pulse.extension.core.TodoAggregateRoot;
import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.event.Event;
import com.damdamdeo.pulse.extension.core.event.EventRepository;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.listener.OnStoredEventListener;

import java.util.List;

public class TodoCommandHandler extends CommandHandler<TodoAggregateRoot, TodoCheckable, TodoId> {

    public TodoCommandHandler(final CommandHandlerRegistry commandHandlerRegistry,
                              final EventRepository<TodoAggregateRoot, TodoCheckable, TodoId> eventRepository,
                              final Transaction transaction,
                              final ExecutionContextProvider executionContextProvider,
                              final List<OnStoredEventListener<TodoId, Event<TodoId>>> onStoredEventListeners,
                              final AggregateIdGenerator aggregateIdGenerator) {
        super(commandHandlerRegistry, eventRepository, transaction, executionContextProvider, onStoredEventListeners,
                aggregateIdGenerator);
    }

    @Override
    protected Class<TodoAggregateRoot> getAggregateRootClass() {
        return TodoAggregateRoot.class;
    }

    @Override
    protected Class<TodoId> getAggregateIdClass() {
        return TodoId.class;
    }
}
