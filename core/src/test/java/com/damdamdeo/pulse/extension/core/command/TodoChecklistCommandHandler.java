package com.damdamdeo.pulse.extension.core.command;

import com.damdamdeo.pulse.extension.core.AggregateIdGenerator;
import com.damdamdeo.pulse.extension.core.TodoChecklistAggregateRoot;
import com.damdamdeo.pulse.extension.core.TodoChecklistCheckable;
import com.damdamdeo.pulse.extension.core.TodoChecklistId;
import com.damdamdeo.pulse.extension.core.event.Event;
import com.damdamdeo.pulse.extension.core.event.EventRepository;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.listener.OnStoredEventListener;

import java.util.List;

public final class TodoChecklistCommandHandler extends CommandHandler<TodoChecklistAggregateRoot, TodoChecklistCheckable, TodoChecklistId> {

    public TodoChecklistCommandHandler(final CommandHandlerRegistry commandHandlerRegistry,
                                       final EventRepository<TodoChecklistAggregateRoot, TodoChecklistCheckable, TodoChecklistId> eventRepository,
                                       final Transaction transaction,
                                       final ExecutionContextProvider executionContextProvider,
                                       final List<OnStoredEventListener<TodoChecklistId, Event<TodoChecklistId>>> onStoredEventListeners,
                                       final AggregateIdGenerator aggregateIdGenerator) {
        super(commandHandlerRegistry, eventRepository, transaction, executionContextProvider, onStoredEventListeners,
                aggregateIdGenerator);
    }

    @Override
    protected Class<TodoChecklistAggregateRoot> getAggregateRootClass() {
        return TodoChecklistAggregateRoot.class;
    }

    @Override
    protected Class<TodoChecklistId> getAggregateIdClass() {
        return TodoChecklistId.class;
    }
}

