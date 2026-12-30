package com.damdamdeo.pulse.extension.core.traceability;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.consumer.AnyAggregateId;
import com.damdamdeo.pulse.extension.core.event.Identifiable;
import com.damdamdeo.pulse.extension.core.event.VersionizedEvent;
import com.damdamdeo.pulse.extension.core.query.Input;

import java.util.List;
import java.util.Map;

public interface TraceAppender {

    <A extends AggregateId> void append(AggregateId aggregateId, List<VersionizedEvent<A>> versionizedEvents,
                                        ExecutionStatus executionStatus) throws TraceAppenderException;

    <A extends AggregateId> void append(Command<A> command, List<VersionizedEvent<A>> versionizedEvents,
                                        ExecutionStatus executionStatus) throws TraceAppenderException;

    <A extends Identifiable, V extends View<A>> void append(Input input, List<V> views,
                                                            ExecutionStatus executionStatus,
                                                            TraceabilityDetails traceabilityDetails)
            throws TraceAppenderException;

    void append(Map<Identifiable, AnyAggregateId> identifiables) throws TraceAppenderException;
}
