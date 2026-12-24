package com.damdamdeo.pulse.extension.file.runtime;

import io.quarkus.runtime.annotations.ConfigPhase;
import io.quarkus.runtime.annotations.ConfigRoot;
import io.smallrye.config.ConfigMapping;

import java.time.Duration;
import java.util.Optional;

@ConfigMapping(prefix = "pulse.file")
@ConfigRoot(phase = ConfigPhase.RUN_TIME)
public interface PulseFileConfig {

    /**
     * filigrane
     *
     * @return filigrane
     */
    Optional<String> filigrane();

    /**
     * cache max-age
     *
     * @return
     */
    Optional<Duration> cacheMaxAge();
}
