package com.damdamdeo.pulse.extension.core.usecase;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.AggregateRoot;
import com.damdamdeo.pulse.extension.core.Checkable;
import com.damdamdeo.pulse.extension.core.UnauthorizedException;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CreationalCommand;
import com.damdamdeo.pulse.extension.core.command.Handled;
import com.damdamdeo.pulse.extension.core.executedby.ExecutionContextProvider;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import com.damdamdeo.pulse.extension.core.permission.ExecutedByResolver;
import com.damdamdeo.pulse.extension.core.permission.PermissionExecutionContext;
import com.damdamdeo.pulse.extension.core.query.AggregateIdDecomposer;
import com.damdamdeo.pulse.extension.core.traceability.ExecutionStatus;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppender;
import com.damdamdeo.pulse.extension.core.traceability.TraceAppenderException;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.Objects;

public abstract class GuardWriteUseCase<K extends AggregateId, C extends Command<K>, A extends AggregateRoot<K, T>, T extends Checkable>
        implements WriteUseCase<K, C, A, T> {

    private final ExecutionContextProvider executionContextProvider;
    private final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider;
    private final ExecutedByResolver executedByResolver;
    private final AggregateIdDecomposer aggregateIdDecomposer;
    private final WriteUseCase<K, C, A, T> decorated;
    private final DistributedLockManager distributedLockManager;
    private final TraceAppender traceAppender;

    public GuardWriteUseCase(final ExecutionContextProvider executionContextProvider,
                             final BackendUserVisibilityRolesProvider backendUserVisibilityRolesProvider,
                             final ExecutedByResolver executedByResolver,
                             final AggregateIdDecomposer aggregateIdDecomposer,
                             final WriteUseCase<K, C, A, T> decorated,
                             final DistributedLockManager distributedLockManager,
                             final TraceAppender traceAppender) {
        this.executionContextProvider = Objects.requireNonNull(executionContextProvider);
        this.backendUserVisibilityRolesProvider = Objects.requireNonNull(backendUserVisibilityRolesProvider);
        this.executedByResolver = Objects.requireNonNull(executedByResolver);
        this.aggregateIdDecomposer = Objects.requireNonNull(aggregateIdDecomposer);
        this.decorated = Objects.requireNonNull(decorated);
        this.distributedLockManager = Objects.requireNonNull(distributedLockManager);
        this.traceAppender = Objects.requireNonNull(traceAppender);
    }

    @Override
    public final Handled<A, T, K> execute(final C command) throws WriteUseCaseException {
        Objects.requireNonNull(command);
        final List<Permission<K, C>> permissions = decorated.permissions();
        final PermissionExecutionContext context = new PermissionExecutionContext(executionContextProvider,
                backendUserVisibilityRolesProvider, executedByResolver, aggregateIdDecomposer);
        // TODO avoid instanceof
        try {
            if (command instanceof CreationalCommand<?>) {
                for (final Permission<K, C> permission : permissions) {
                    if (permission.allow(command, context)) {
                        final Handled<A, T, K> executed = decorated.execute(command);
                        traceAppender.append(executed.id(), executed.events(), ExecutionStatus.SUCCESS);
                        return executed;
                    }
                }
                throw new UnauthorizedException();
            } else {
                try {
                    for (final Permission<K, C> permission : permissions) {
                        if (permission.allow(command.id().linkTo(), command, context)) {
                            try {
                                final Handled<A, T, K> executed = distributedLockManager.executeWithLock(command, new UseCaseExecutor<K, C, A, T>() {

                                    @Override
                                    public Handled<A, T, K> execute(final C command) throws WriteUseCaseException {
                                        Objects.requireNonNull(command);
                                        return decorated.execute(command);
                                    }
                                });
                                traceAppender.append(command, executed.events(), ExecutionStatus.SUCCESS);
                                return executed;
                            } catch (final LockingException exception) {
                                throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
                            }
                        }
                    }
                    traceAppender.append(command, List.of(), ExecutionStatus.FAILED_UNAUTHORIZED);
                    throw new UnauthorizedException();
                } catch (final WriteUseCaseException exception) {
                    if (WriteUseCaseExceptionCode.BUSINESS_FAILURE.equals(exception.writeUseCaseExceptionCode())) {
                        traceAppender.append(command, List.of(), ExecutionStatus.FAILED_BUSINESS);
                    }
                    throw exception;
                }
            }
        } catch (final UnauthorizedException exception) {
            throw new WriteUseCaseException(new UnauthorizedException());
        } catch (final TraceAppenderException exception) {
            throw new WriteUseCaseException(exception, WriteUseCaseExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }

    @Override
    public List<Permission<K, C>> permissions() {
        return decorated.permissions();
    }
}
