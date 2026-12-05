package com.damdamdeo.pulse.extension.consumer.runtime.aggregateroot;

import com.damdamdeo.pulse.extension.core.consumer.Purpose;
import com.damdamdeo.pulse.extension.core.consumer.aggregateroot.AsyncAggregateRootChannelMessageHandler;
import com.damdamdeo.pulse.extension.core.consumer.aggregateroot.AsyncAggregateRootChannelMessageHandlerProvider;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Singleton
@Unremovable
@Reserve
@Priority(0)
public final class DefaultAsyncAggregateRootChannelMessageHandlerProvider implements AsyncAggregateRootChannelMessageHandlerProvider<JsonNode> {

    private final Instance<AsyncAggregateRootChannelMessageHandler<JsonNode>> aggregateRootChannelMessageHandlers;

    private final Map<Purpose, List<AsyncAggregateRootChannelMessageHandler<JsonNode>>> cache;

    public DefaultAsyncAggregateRootChannelMessageHandlerProvider(@Any final Instance<AsyncAggregateRootChannelMessageHandler<JsonNode>> aggregateRootChannelMessageHandlers) {
        this.aggregateRootChannelMessageHandlers = Objects.requireNonNull(aggregateRootChannelMessageHandlers);
        this.cache = new HashMap<>();
    }

    @Override
    public List<AsyncAggregateRootChannelMessageHandler<JsonNode>> provideForTarget(final Purpose purpose) {
        Objects.requireNonNull(purpose);
        return cache.computeIfAbsent(purpose, target1 ->
                aggregateRootChannelMessageHandlers.select(AsyncAggregateRootConsumerChannel.Literal.of(target1.name())).stream().toList());
    }
}
