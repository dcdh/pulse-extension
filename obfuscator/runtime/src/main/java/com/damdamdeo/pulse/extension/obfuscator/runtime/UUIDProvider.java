package com.damdamdeo.pulse.extension.obfuscator.runtime;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;

import java.util.UUID;

@ApplicationScoped
@Unremovable
@Reserve
@Priority(0)
public class UUIDProvider {

    public UUID provide() {
        return UUID.randomUUID();
    }
}
