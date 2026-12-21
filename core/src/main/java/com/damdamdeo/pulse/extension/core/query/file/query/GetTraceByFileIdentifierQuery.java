package com.damdamdeo.pulse.extension.core.query.file.query;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.UnauthorizedException;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.executedby.UsernameDecoder;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.query.GenericQuery;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseExceptionCode;
import com.damdamdeo.pulse.extension.core.query.file.FileIdentifier;
import com.damdamdeo.pulse.extension.core.query.file.traceability.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GetTraceByFileIdentifierQuery implements GenericQuery<FileIdentifier, List<Traceability>> {

    private final TokenRepository tokenRepository;
    private final ExecutionContextProvider executionContextProvider;
    private final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider;
    private final UsernameDecoder usernameDecoder;

    public GetTraceByFileIdentifierQuery(final TokenRepository tokenRepository,
                                         final ExecutionContextProvider executionContextProvider,
                                         final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                                         final UsernameDecoder usernameDecoder) {
        this.tokenRepository = Objects.requireNonNull(tokenRepository);
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
        this.backendUserVisibilityRolesProvider = Objects.requireNonNull(backendUserVisibilityRolesProvider);
        this.usernameDecoder = Objects.requireNonNull(usernameDecoder);
    }

    @Override
    public List<Traceability> execute(final FileIdentifier fileIdentifier) throws QueryUseCaseException {
        Objects.requireNonNull(fileIdentifier);
        try {
            final ExecutionContext provided = executionContextProvider.provide();
            final List<String> visibilityRoles = backendUserVisibilityRolesProvider.provide();
            if (!provided.hasAnyRole(visibilityRoles)) {
                throw new QueryUseCaseException(new UnauthorizedException());
            }
            final List<EncryptedTraceability> encryptedTraceabilityData = tokenRepository.listByFileIdentifierOrderByDownloadedAtAsc(fileIdentifier);
            final List<Traceability> traceabilityData = new ArrayList<>(encryptedTraceabilityData.size());
            for (final EncryptedTraceability encryptedTraceability : encryptedTraceabilityData) {
                traceabilityData.add(new Traceability(
                        encryptedTraceability.token(),
                        encryptedTraceability.fileIdentifier(),
                        new DownloadedBy(encryptedTraceability.encryptedDownloadedBy().executedByEncoded().to(
                                usernameDecoder)),
                        encryptedTraceability.downloadedAt()
                ));
            }
            return traceabilityData;
        } catch (final TokenRepositoryException exception) {
            throw new QueryUseCaseException(exception, QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }
}
