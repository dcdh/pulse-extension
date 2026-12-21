package com.damdamdeo.pulse.extension.core.query.file.query;

import com.damdamdeo.pulse.extension.core.ExecutionContext;
import com.damdamdeo.pulse.extension.core.UnauthorizedException;
import com.damdamdeo.pulse.extension.core.encryption.Decrypted;
import com.damdamdeo.pulse.extension.core.encryption.DecryptionException;
import com.damdamdeo.pulse.extension.core.encryption.DecryptionService;
import com.damdamdeo.pulse.extension.core.encryption.Encrypted;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.executedby.UsernameDecoder;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.query.GenericQuery;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseException;
import com.damdamdeo.pulse.extension.core.query.QueryUseCaseExceptionCode;
import com.damdamdeo.pulse.extension.core.query.UnableToResolveException;
import com.damdamdeo.pulse.extension.core.query.file.EncryptedFileInfo;
import com.damdamdeo.pulse.extension.core.query.file.FileContent;
import com.damdamdeo.pulse.extension.core.query.file.FileRepository;
import com.damdamdeo.pulse.extension.core.query.file.FileRepositoryException;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.FiligraneApplier;
import com.damdamdeo.pulse.extension.core.query.file.filigrane.UnableToApplyFiligraneException;
import com.damdamdeo.pulse.extension.core.query.file.traceability.TokenApplier;
import com.damdamdeo.pulse.extension.core.query.file.traceability.TokenApplierException;

import java.util.List;
import java.util.Objects;

// TODO extract into another module File
// TODO do not use a QueryUseCaseException, use a DownloadException instead
public final class DownloadQuery implements GenericQuery<DownloadInput, FileContent> {

    private final FileRepository fileRepository;
    private final ExecutionContextProvider executionContextProvider;
    private final ExecutedByResolver executedByResolver;
    private final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider;
    private final DecryptionService decryptionService;
    private final FiligraneApplier filigraneApplier;
    private final TokenApplier tokenApplier;
    private final UsernameDecoder usernameDecoder;

    public DownloadQuery(final FileRepository fileRepository,
                         final ExecutionContextProvider executionContextProvider,
                         final ExecutedByResolver executedByResolver,
                         final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                         final DecryptionService decryptionService,
                         final FiligraneApplier filigraneApplier,
                         final TokenApplier tokenApplier,
                         final UsernameDecoder usernameDecoder) {
        this.fileRepository = Objects.requireNonNull(fileRepository);
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
        this.executedByResolver = Objects.requireNonNull(executedByResolver);
        this.backendUserVisibilityRolesProvider = Objects.requireNonNull(backendUserVisibilityRolesProvider);
        this.decryptionService = Objects.requireNonNull(decryptionService);
        this.filigraneApplier = Objects.requireNonNull(filigraneApplier);
        this.tokenApplier = Objects.requireNonNull(tokenApplier);
        this.usernameDecoder = Objects.requireNonNull(usernameDecoder);
    }

    @Override
    public FileContent execute(final DownloadInput downloadInput) throws QueryUseCaseException {
        Objects.requireNonNull(downloadInput);
        try {
            final ExecutionContext provided = executionContextProvider.provide();
            final List<String> visibilityRoles = backendUserVisibilityRolesProvider.provide();
            final EncryptedFileInfo encryptedFileInfo = fileRepository.getFileInfoByFileIdentifier(downloadInput.fileIdentifier());
            final ExecutedBy executedByFromUploader = encryptedFileInfo.encryptedUploadedBy().executedByEncoded().to(usernameDecoder);
            final boolean uploader = executedByFromUploader.equals(provided.executedBy());
            if (!uploader
                    && !provided.hasAnyRole(visibilityRoles)
                    && executedByResolver.resolve(encryptedFileInfo.encryptedUploadedBy().executedByEncoded().ownedBy())
                    .stream().noneMatch(executedByEligible -> provided.executedBy().equals(executedByEligible))) {
                throw new QueryUseCaseException(new UnauthorizedException());
            }
            final FileContent fileContent = fileRepository.getFileContentByFileIdentifier(downloadInput.fileIdentifier());
            final Decrypted<FileContent> decryptedFileContent = decryptionService.decrypt(Encrypted.of(fileContent.content(), fileContent.contentLength().contentLength()), encryptedFileInfo.ownedBy(),
                    decrypted -> new Decrypted<>(
                            new FileContent(
                                    fileContent.id(),
                                    fileContent.contentType(),
                                    fileContent.contentLength(),
                                    decrypted.payload())
                    ));
            final FileContent filigranedFileContent = filigraneApplier.apply(decryptedFileContent.payload());
            return tokenApplier.apply(filigranedFileContent, encryptedFileInfo.ownedBy());
        } catch (final FileRepositoryException | UnableToResolveException
                       | DecryptionException | TokenApplierException | UnableToApplyFiligraneException exception) {
            throw new QueryUseCaseException(exception, QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }
}
