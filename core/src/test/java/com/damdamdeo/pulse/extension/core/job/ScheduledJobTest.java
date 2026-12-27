package com.damdamdeo.pulse.extension.core.job;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandId;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.pagination.Pagination;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseExceptionCode;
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
    private PaginatedResultQueryUseCase<TestId, TestInput, TestView, MultiplePageableResult<TestId, TestView>> queryUseCase;

    @Mock
    private WriteUseCase<TestId, TestCommand, TestAggregate, TestCheckable, TestView> writeUseCase;

    @Mock
    private ResultProcessor resultProcessor;

    @Mock
    private MultiplePageableResult<TestId, TestView> firstResult;

    @Mock
    private MultiplePageableResult<TestId, TestView> secondResult;

    private TestScheduledJob scheduledJob;

    @BeforeEach
    void setUp() {
        scheduledJob = new TestScheduledJob(jobUnblockingLockManager, executionContextOverloader,
                queryUseCase, writeUseCase, resultProcessor
        );
    }

    @Test
    void shouldExecuteEveryCommandAndCleanContextForSinglePage() throws Exception {
        // given
        final TestCommand firstCommand = new TestCommand(new TestId("first"));
        final TestCommand secondCommand = new TestCommand(new TestId("second"));
        final TestView firstView = new TestView(ViewId.from(firstCommand.aggregateId()));
        final TestView secondView = new TestView(ViewId.from(secondCommand.aggregateId()));
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size()))).willReturn(firstResult);
        given(firstResult.projectionIds()).willReturn(Set.of(
                ViewId.from(firstCommand.aggregateId()),
                ViewId.from(secondCommand.aggregateId())));
        given(firstResult.views()).willReturn(List.of(firstView, secondView));
        given(resultProcessor.process(firstView)).willReturn(firstCommand);
        given(resultProcessor.process(secondView)).willReturn(secondCommand);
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
                writeUseCase
        );
        inOrder.verify(executionContextOverloader).overload(JOB_NAME);
        inOrder.verify(queryUseCase).execute(INPUT, new Pagination(0, CHUNK_SIZE.size()));
        inOrder.verify(resultProcessor).process(firstView);
        inOrder.verify(writeUseCase).execute(firstCommand);
        inOrder.verify(resultProcessor).process(secondView);
        inOrder.verify(writeUseCase).execute(secondCommand);
        inOrder.verify(executionContextOverloader).clean(JOB_NAME);
    }

    @Test
    void shouldKeepPageAtZeroWhenTwoExecutionsReturnDifferentAggregateIds() throws Exception {
        // given
        final TestCommand firstCommand = new TestCommand(new TestId("first"));
        final TestCommand secondCommand = new TestCommand(new TestId("second"));
        final TestView firstView = new TestView(ViewId.from(firstCommand.aggregateId()));
        final TestView secondView = new TestView(ViewId.from(secondCommand.aggregateId()));
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size())))
                .willReturn(firstResult, secondResult);
        given(firstResult.projectionIds()).willReturn(Set.of(
                ViewId.from(firstCommand.aggregateId())));
        given(secondResult.projectionIds()).willReturn(Set.of(
                ViewId.from(secondCommand.aggregateId())));
        given(firstResult.views()).willReturn(List.of(firstView));
        given(secondResult.views()).willReturn(List.of(secondView));
        given(resultProcessor.process(firstView)).willReturn(firstCommand);
        given(resultProcessor.process(secondView)).willReturn(secondCommand);
        given(firstResult.hasNext()).willReturn(true);
        given(secondResult.hasNext()).willReturn(false);

        // when
        scheduledJob.execute();

        // then
        final InOrder inOrder = inOrder(queryUseCase, writeUseCase, executionContextOverloader);
        inOrder.verify(queryUseCase).execute(INPUT, new Pagination(0, CHUNK_SIZE.size()));
        inOrder.verify(writeUseCase).execute(firstCommand);
        inOrder.verify(queryUseCase).execute(INPUT, new Pagination(0, CHUNK_SIZE.size()));
        inOrder.verify(writeUseCase).execute(secondCommand);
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
        then(writeUseCase).shouldHaveNoInteractions();
    }

    @Test
    void shouldWrapDomainExceptionStopFollowingCommandsAndCleanContext() throws Exception {
        // given
        final TestCommand failingCommand = new TestCommand(new TestId("failing"));
        final TestCommand ignoredCommand = new TestCommand(new TestId("ignored"));
        final TestView failingView = new TestView(ViewId.from(failingCommand.aggregateId()));
        final TestView ignoredView = new TestView(ViewId.from(ignoredCommand.aggregateId()));
        final WriteUseCaseException useCaseException = new WriteUseCaseException(
                new RuntimeException("domain failure"),
                WriteUseCaseExceptionCode.BUSINESS_FAILURE
        );
        executeLockedJobWhenCalled();
        given(queryUseCase.execute(INPUT, new Pagination(0, CHUNK_SIZE.size())))
                .willReturn(firstResult);
        given(firstResult.projectionIds()).willReturn(Set.of(
                ViewId.from(failingCommand.aggregateId()),
                ViewId.from(ignoredCommand.aggregateId())));
        given(firstResult.views()).willReturn(List.of(failingView, ignoredView));
        given(resultProcessor.process(failingView)).willReturn(failingCommand);
        given(writeUseCase.execute(failingCommand)).willThrow(useCaseException);

        // when
        final JobExecutionException exception = assertThrows(
                JobExecutionException.class,
                scheduledJob::execute
        );

        // then
        assertSame(useCaseException, exception.getCause());
        then(writeUseCase).should(never()).execute(ignoredCommand);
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
        then(writeUseCase).shouldHaveNoInteractions();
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

    public record TestView(ViewId<TestId> id) implements View<TestId> {

        @Override
        public List<String> actions() {
            return List.of();
        }
    }

    public record TestCommand(TestId aggregateId) implements Command<TestId> {

        @Override
        public CommandId<TestId> id() {
            return CommandId.from(aggregateId);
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

        TestCommand process(TestView result);
    }

    public static final class TestScheduledJob extends SimpleScheduledJob<
            TestId,
            TestInput,
            TestView,
            MultiplePageableResult<TestId, TestView>,
            TestCommand,
            TestAggregate,
            TestCheckable> {

        private final ResultProcessor resultProcessor;

        public TestScheduledJob(
                final JobUnblockingLockManager jobUnblockingLockManager,
                final ExecutionContextOverloader executionContextOverloader,
                final PaginatedResultQueryUseCase<TestId, TestInput, TestView,
                        MultiplePageableResult<TestId, TestView>> queryUseCase,
                final WriteUseCase<TestId, TestCommand, TestAggregate, TestCheckable, TestView> writeUseCase,
                final ResultProcessor resultProcessor) {
            super(jobUnblockingLockManager, executionContextOverloader, queryUseCase, writeUseCase);
            this.resultProcessor = resultProcessor;
        }

        @Override
        protected TestInput input() {
            return INPUT;
        }

        @Override
        protected TestCommand process(final TestView view) {
            Objects.requireNonNull(view);
            return resultProcessor.process(view);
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
