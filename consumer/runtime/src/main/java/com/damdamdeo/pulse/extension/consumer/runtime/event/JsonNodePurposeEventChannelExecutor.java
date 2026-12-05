package com.damdamdeo.pulse.extension.consumer.runtime.event;

import com.damdamdeo.pulse.extension.core.consumer.DecryptedPayloadToPayloadMapper;
import com.damdamdeo.pulse.extension.core.consumer.checker.SequentialEventChecker;
import com.damdamdeo.pulse.extension.core.consumer.event.AggregateRootLoader;
import com.damdamdeo.pulse.extension.core.consumer.event.AsyncEventChannelMessageHandlerProvider;
import com.damdamdeo.pulse.extension.core.consumer.event.DefaultPurposeEventChannelExecutor;
import com.damdamdeo.pulse.extension.core.encryption.DecryptionService;
import com.damdamdeo.pulse.extension.core.executedby.UsernameDecoder;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Singleton;
import tools.jackson.databind.JsonNode;

@Singleton
@Unremovable
@Reserve
@Priority(0)
public final class JsonNodePurposeEventChannelExecutor extends DefaultPurposeEventChannelExecutor<JsonNode> {

    public JsonNodePurposeEventChannelExecutor(final DecryptionService decryptionService,
                                               final DecryptedPayloadToPayloadMapper<JsonNode> decryptedPayloadToPayloadMapper,
                                               final AggregateRootLoader<JsonNode> aggregateRootLoader,
                                               final AsyncEventChannelMessageHandlerProvider<JsonNode> asyncEventChannelMessageHandlerProvider,
                                               final SequentialEventChecker sequentialEventChecker,
                                               final UsernameDecoder usernameDecoder) {
        super(decryptionService, decryptedPayloadToPayloadMapper, aggregateRootLoader, asyncEventChannelMessageHandlerProvider,
                sequentialEventChecker, usernameDecoder);
    }
}
