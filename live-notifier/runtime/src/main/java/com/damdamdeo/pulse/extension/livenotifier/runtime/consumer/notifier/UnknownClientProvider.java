package com.damdamdeo.pulse.extension.livenotifier.runtime.consumer.notifier;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;

@ApplicationScoped
@Reserve
@Priority(0)
@Unremovable
public final class UnknownClientProvider implements ClientProvider {

    @Override
    public Client provide() {
        return new UnknownClient();
    }
}
