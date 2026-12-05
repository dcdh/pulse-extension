package com.damdamdeo.pulse.extension.writer.runtime;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;

import java.time.Instant;

@ApplicationScoped
@Unremovable
@Reserve
@Priority(0)
public class DefaultInstantProvider implements InstantProvider {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
