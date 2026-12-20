package com.damdamdeo.pulse.extension.core.job;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.spec.Checker;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCase;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.DomainUseCaseExceptionCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ScheduledJobTest {

    private static final JobName JOB_NAME = new JobName("TestScheduledJob");
    private static final TestInput INPUT = new TestInput();
    private static final ChunkSize CHUNK_SIZE = new ChunkSize(25);

    @Mock
    private JobUnblockingLockManager jobUnblockingLockManager;

    @Mock
    private ExecutionContextOverloader executionContextOverloader;

    @Mock
    private PaginatedResultQueryUseCase<TestId, TestInput, TestProjection, MultiplePageableResult<TestId, TestProjection, TestCheckable>, TestCheckable> queryUseCase;

    @Mock
    private DomainUseCase<TestId, TestCommand, TestAggregate, TestCheckable> domainUseCase;

    @Mock
    private ResultProcessor resultProcessor;

    @Mock
    private MultiplePageableResult<TestId, TestProjection, TestCheckable> firstResult;

    @Mock
    private MultiplePageableResult<TestId, TestProjection, TestCheckable> secondResult;

    private TestScheduledJob scheduledJob;

    @BeforeEach
    void setUp() {
        scheduledJob = new TestScheduledJob(jobUnblockingLockManager, executionContextOverloader,
                queryUseCase, domainUseCase, resultProcessor
        );
    }

    @Test
    void shouldExecuteEveryCommandAndCleanContextForSinglePage() throws Exception {
        // given
        final TestCommand firstCommand = new TestCommand(new TestId("first"));
        final TestCommand secondCommand = new TestCommand(new TestId("second"));
        final TestProjection firstProjection = new TestProjection(ProjectionId.from(firstCommand.aggregateId()));
        final TestProjection secondProjection = new TestProjection(ProjectionId.from(secondCommand.aggregateId()));
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size()))).willReturn(firstResult);
        given(firstResult.projectionIds()).willReturn(Set.of(
                ProjectionId.from(firstCommand.aggregateId()),
                ProjectionId.from(secondCommand.aggregateId())));
        given(firstResult.projections()).willReturn(List.of(firstProjection, secondProjection));
        given(resultProcessor.process(firstProjection)).willReturn(firstCommand);
        given(resultProcessor.process(secondProjection)).willReturn(secondCommand);
        given(firstResult.hasNext()).willReturn(false);

        // when
        scheduledJob.execute();

        // then
        then(jobUnblockingLockManager).should()
                .executeWithUnblockingLock(eq(JOB_NAME), any(JobExecutor.class));
        final InOrder inOrder = inOrder(
                executionContextOverloader,
                queryUseCase,
                resultProcessor,
                domainUseCase
        );
        inOrder.verify(executionContextOverloader).overload(JOB_NAME);
        inOrder.verify(queryUseCase).execute(INPUT, new Pagination(0, CHUNK_SIZE.size()));
        inOrder.verify(resultProcessor).process(firstProjection);
        inOrder.verify(domainUseCase).execute(firstCommand);
        inOrder.verify(resultProcessor).process(secondProjection);
        inOrder.verify(domainUseCase).execute(secondCommand);
        inOrder.verify(executionContextOverloader).clean(JOB_NAME);
    }

    @Test
    void shouldKeepPageAtZeroWhenTwoExecutionsReturnDifferentAggregateIds() throws Exception {
        // given
        final TestCommand firstCommand = new TestCommand(new TestId("first"));
        final TestCommand secondCommand = new TestCommand(new TestId("second"));
        final TestProjection firstProjection = new TestProjection(ProjectionId.from(firstCommand.aggregateId()));
        final TestProjection secondProjection = new TestProjection(ProjectionId.from(secondCommand.aggregateId()));
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size())))
                .willReturn(firstResult, secondResult);
        given(firstResult.projectionIds()).willReturn(Set.of(
                ProjectionId.from(firstCommand.aggregateId())));
        given(secondResult.projectionIds()).willReturn(Set.of(
                ProjectionId.from(secondCommand.aggregateId())));
        given(firstResult.projections()).willReturn(List.of(firstProjection));
        given(secondResult.projections()).willReturn(List.of(secondProjection));
        given(resultProcessor.process(firstProjection)).willReturn(firstCommand);
        given(resultProcessor.process(secondProjection)).willReturn(secondCommand);
        given(firstResult.hasNext()).willReturn(true);
        given(secondResult.hasNext()).willReturn(false);

        // when
        scheduledJob.execute();

        // then
        final InOrder inOrder = inOrder(queryUseCase, domainUseCase, executionContextOverloader);
        inOrder.verify(queryUseCase).execute(INPUT, new Pagination(0, CHUNK_SIZE.size()));
        inOrder.verify(domainUseCase).execute(firstCommand);
        inOrder.verify(queryUseCase).execute(INPUT, new Pagination(0, CHUNK_SIZE.size()));
        inOrder.verify(domainUseCase).execute(secondCommand);
        inOrder.verify(executionContextOverloader).clean(JOB_NAME);
    }

    @Test
    void shouldWrapQueryExceptionAndAlwaysCleanContext() throws Exception {
        // given
        final QueryUseCaseException queryException = new QueryUseCaseException(
                new RuntimeException("query failure"),
                QueryUseCaseExceptionCode.INFRASTRUCTURE_FAILURE
        );
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size()))).willThrow(queryException);

        // when
        final JobExecutionException exception = assertThrows(
                JobExecutionException.class,
                scheduledJob::execute
        );

        // then
        assertSame(queryException, exception.getCause());
        then(executionContextOverloader).should().clean(JOB_NAME);
        then(resultProcessor).shouldHaveNoInteractions();
        then(domainUseCase).shouldHaveNoInteractions();
    }

    @Test
    void shouldWrapDomainExceptionStopFollowingCommandsAndCleanContext() throws Exception {
        // given
        final TestCommand failingCommand = new TestCommand(new TestId("failing"));
        final TestCommand ignoredCommand = new TestCommand(new TestId("ignored"));
        final TestProjection failingProjection = new TestProjection(ProjectionId.from(failingCommand.aggregateId()));
        final TestProjection ignoredProjection = new TestProjection(ProjectionId.from(ignoredCommand.aggregateId()));
        final DomainUseCaseException useCaseException = new DomainUseCaseException(
                new RuntimeException("domain failure"),
                DomainUseCaseExceptionCode.BUSINESS_FAILURE
        );
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size())))
                .willReturn(firstResult);
        given(firstResult.projectionIds()).willReturn(Set.of(
                ProjectionId.from(failingCommand.aggregateId()),
                ProjectionId.from(ignoredCommand.aggregateId())));
        given(firstResult.projections()).willReturn(List.of(failingProjection, ignoredProjection));
        given(resultProcessor.process(failingProjection)).willReturn(failingCommand);
        given(domainUseCase.execute(failingCommand)).willThrow(useCaseException);

        // when
        final JobExecutionException exception = assertThrows(
                JobExecutionException.class,
                scheduledJob::execute
        );

        // then
        assertSame(useCaseException, exception.getCause());
        then(domainUseCase).should(never()).execute(ignoredCommand);
        then(executionContextOverloader).should().clean(JOB_NAME);
    }

    @Test
    void shouldWrapLockingExceptionWithoutChangingExecutionContext() throws Exception {
        // given
        final JobLockingException lockingException = new JobLockingException(
                new RuntimeException("lock failure")
        );
        willThrow(lockingException)
                .given(jobUnblockingLockManager)
                .executeWithUnblockingLock(eq(JOB_NAME), any(JobExecutor.class));

        // when
        final JobExecutionException exception = assertThrows(
                JobExecutionException.class,
                scheduledJob::execute
        );

        // then
        assertSame(lockingException, exception.getCause());
        then(executionContextOverloader).shouldHaveNoInteractions();
        then(queryUseCase).shouldHaveNoInteractions();
        then(domainUseCase).shouldHaveNoInteractions();
    }

    @Test
    void shouldDeriveJobNameFromConcreteClassName() {
        // given
        final String expectedName = "TestScheduledJob";

        // when
        final JobName jobName = scheduledJob.jobName();

        // then
        assertEquals(expectedName, jobName.name());
    }

    private void executeLockedJobWhenCalled() throws Exception {
        willAnswer(invocation -> {
            invocation.getArgument(1, JobExecutor.class).execute();
            return null;
        }).given(jobUnblockingLockManager)
                .executeWithUnblockingLock(eq(JOB_NAME), any(JobExecutor.class));
    }

    public record TestId(String id) implements AggregateId {
    }

    public record TestInput() implements Input {
    }

    public record TestProjection(ProjectionId<TestId> id) implements Projection<TestId, TestCheckable> {

        @Override
        public List<Checker<TestCheckable>> checkers() {
            return List.of();
        }

        @Override
        public TestCheckable checkable() {
            return null;
        }
    }

    public record TestCommand(TestId aggregateId) implements Command<TestId> {

        @Override
        public com.damdamdeo.pulse.extension.core.command.CommandId<TestId> id() {
            return com.damdamdeo.pulse.extension.core.command.CommandId.from(aggregateId);
        }
    }

    public static final class TestCheckable implements Checkable {
    }

    public static final class TestAggregate extends AggregateRoot<TestId, TestCheckable> {

        private TestAggregate(final TestId id) {
            super(id);
        }

        @Override
        public Behavior<TestId, TestCheckable> behavior(final Behavior.BehaviorBuilder<TestId, TestCheckable> behaviorBuilder) {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public BelongsTo belongsTo() {
            throw new IllegalStateException("Should not be called");
        }

        @Override
        public OwnedBy ownedBy() {
            throw new IllegalStateException("Should not be called");
        }
    }

    public interface ResultProcessor {

        TestCommand process(TestProjection result);
    }

    public static final class TestScheduledJob extends SimpleScheduledJob<
            TestId,
            TestInput,
            TestProjection,
            MultiplePageableResult<TestId, TestProjection, TestCheckable>,
            TestCommand,
            TestAggregate,
            TestCheckable> {

        private final ResultProcessor resultProcessor;

        public TestScheduledJob(
                final JobUnblockingLockManager jobUnblockingLockManager,
                final ExecutionContextOverloader executionContextOverloader,
                final PaginatedResultQueryUseCase<TestId, TestInput, TestProjection,
                        MultiplePageableResult<TestId, TestProjection, TestCheckable>, TestCheckable> queryUseCase,
                final DomainUseCase<TestId, TestCommand, TestAggregate, TestCheckable> domainUseCase,
                final ResultProcessor resultProcessor) {
            super(jobUnblockingLockManager, executionContextOverloader, queryUseCase, domainUseCase);
            this.resultProcessor = resultProcessor;
        }

        @Override
        protected TestInput input() {
            return INPUT;
        }

        @Override
        protected TestCommand process(final TestProjection projection) {
            Objects.requireNonNull(projection);
            return resultProcessor.process(projection);
        }

        @Override
        protected ChunkSize chunkSize() {
            return CHUNK_SIZE;
        }

        @Override
        public Cron cron() {
            return new Cron("0 0 12 * * ?");
        }
    }
}
