package com.damdamdeo.pulse.extension.consumer.runtime.aggregateroot;

import com.damdamdeo.pulse.extension.core.consumer.DecryptedPayloadToPayloadMapper;
import com.damdamdeo.pulse.extension.core.consumer.aggregateroot.AsyncAggregateRootChannelMessageHandlerProvider;
import com.damdamdeo.pulse.extension.core.consumer.aggregateroot.DefaultPurposeAggregateRootChannelExecutor;
import com.damdamdeo.pulse.extension.core.consumer.checker.SequentialEventChecker;
import com.damdamdeo.pulse.extension.core.encryption.DecryptionService;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;
import tools.jackson.databind.JsonNode;

@Singleton
@Unremovable
@Reserve
@Priority(0)
public final class JsonNodePurposeAggregateRootChannelExecutor extends DefaultPurposeAggregateRootChannelExecutor<JsonNode> {

    public JsonNodePurposeAggregateRootChannelExecutor(final DecryptionService decryptionService,
                                                       final DecryptedPayloadToPayloadMapper<JsonNode> decryptedPayloadToPayloadMapper,
                                                       final AsyncAggregateRootChannelMessageHandlerProvider<JsonNode> asyncAggregateRootChannelMessageHandlerProvider,
                                                       final SequentialEventChecker sequentialEventChecker) {
        super(decryptionService, decryptedPayloadToPayloadMapper, asyncAggregateRootChannelMessageHandlerProvider, sequentialEventChecker);
    }
}
