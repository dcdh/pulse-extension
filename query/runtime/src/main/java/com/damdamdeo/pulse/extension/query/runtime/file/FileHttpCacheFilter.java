package com.damdamdeo.pulse.extension.query.runtime.file;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.util.Optional;

@CacheProcessing
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class FileHttpCacheFilter implements ContainerResponseFilter {

    @Inject
    SecurityIdentity securityIdentity;

    @ConfigProperty(name = "pulse.query.file.cache-max-age")
    Optional<Duration> cacheMaxAge;

    @Override
    public void filter(final ContainerRequestContext request, final ContainerResponseContext response) {
        // Only successful, already-authorized file responses may be cached by the browser.
        final boolean cacheable = response.getStatus() == 200 && !securityIdentity.isAnonymous()
                && cacheMaxAge.isPresent();
        response.getHeaders().putSingle(HttpHeaders.CACHE_CONTROL, cacheable ?
                "private, max-age=%d, must-revalidate".formatted(cacheMaxAge.get().getSeconds()) : "no-store");
        // Browser caches must not reuse a document for a different session or bearer token.
        response.getHeaders().add(HttpHeaders.VARY, "Cookie, Authorization");
    }
}
