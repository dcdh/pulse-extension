package com.damdamdeo.pulse.extension.encryption.storage.runtime;

import com.damdamdeo.pulse.extension.core.encryption.Passphrase;
import io.quarkus.arc.Unremovable;
import io.quarkus.runtime.StartupEvent;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Reserve;

import java.util.Objects;
import java.util.logging.Logger;

@ApplicationScoped
@Reserve
@Priority(0)
@Unremovable
public class DefaultPassphraseObfuscator implements PassphraseObfuscator {

    final Logger LOGGER = Logger.getLogger(DefaultPassphraseObfuscator.class.getName());

    @Override
    public Passphrase obfuscate(final Passphrase passphrase) {
        return Objects.requireNonNull(passphrase);
    }

    void onStart(@Observes final StartupEvent startupEvent) {
        LOGGER.warning("Using default passphrase obfuscator");
    }
}
