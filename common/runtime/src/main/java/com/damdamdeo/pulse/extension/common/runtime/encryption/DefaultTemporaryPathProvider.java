package com.damdamdeo.pulse.extension.common.runtime.encryption;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
@Unremovable
@Reserve
@Priority(0)
public class DefaultTemporaryPathProvider implements TemporaryPathProvider {

    @Override
    public Path provide() throws IOException {
        return Files.createTempFile("pulse-encrypted-", ".pgp");
    }
}
