package com.damdamdeo.pulse.extension.core.event;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;

import java.util.List;
import java.util.Optional;

public interface EventRepository<A extends AggregateRoot<K, T>, T extends Checkable, K extends AggregateId> {

    void save(List<VersionizedEvent<K>> events, AggregateRoot<K, T> aggregateRoot, ExecutedBy executedBy) throws EventStoreException;

    List<ExecutedByEvent<K>> loadOrderByVersionASC(K id) throws EventStoreException;

    List<ExecutedByEvent<K>> loadOrderByVersionASC(K id, AggregateVersion aggregateVersionRequested) throws EventStoreException;

    Optional<VersionizedAggregateRoot<A>> findLastVersionById(K id);

    Optional<AggregateVersion> findLastAggregateVersionById(K id);

    List<EventMetadata> findEventMetadataByIdOrderByVersionASC(K id);

    List<EventMetadata> findEventMetadataByIdAndEventsOrderByVersionASC(K id, List<Class<? extends Event<K>>> events);

    boolean hasEventsFor(K id);
}
