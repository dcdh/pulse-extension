package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.event.EventAppender;
import com.damdamdeo.pulse.extension.core.spec.Checker;

public interface CommandHandler<K extends AggregateId, T extends Checkable, C extends Command<K>> {

    void handle(C command, ExecutionContext executionContext, EventAppender<K> eventAppender);

    default Checker<T> checker(final C command) {
        return null;
    }
}
