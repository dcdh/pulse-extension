package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.TodoCheckable;
import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.UnauthorizedException;
import com.damdamdeo.pulse.extension.core.query.*;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;
import io.quarkus.arc.Unremovable;
import io.quarkus.test.QuarkusExtensionTest;
import jakarta.annotation.Priority;
import jakarta.decorator.Decorator;
import jakarta.decorator.Delegate;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GuardQueryUseCaseTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot(javaArchive -> javaArchive.addClasses(StubPassphraseProvider.class,
                    TodoProjection.class, TodoChecklistProjection.class))
            .withConfigurationResource("application.properties");

    record ListTodos() implements Input {
    }

    @Inject
    StubQueryUseCaseCaller stubQueryUseCaseCaller;

    static class NoAudienceQueryUseCase implements MultipleResultQueryUseCase<TodoId, ListTodos, TodoProjection, MultipleResult<TodoId, TodoProjection, TodoCheckable>, TodoCheckable> {

        @Override
        public MultipleResult<TodoId, TodoProjection, TodoCheckable> execute(final ListTodos input) throws QueryUseCaseException {
            return new MultipleResult<>(List.of());
        }

        @Override
        public List<Permission<TodoId>> permissions() {
            return List.of();
        }
    }

    @ApplicationScoped
    static class StubQueryUseCaseCaller {

        private List<String> called = new ArrayList<>();

        public void add(final String call) {
            Objects.requireNonNull(call);
            this.called.add(call);
        }

        public List<String> called() {
            return called;
        }
    }

    @Unremovable
    @Priority(2)
    @Decorator
    static class StubQueryUseCase implements MultipleResultQueryUseCase<TodoId, ListTodos, TodoProjection, MultipleResult<TodoId, TodoProjection, TodoCheckable>, TodoCheckable> {

        @Inject
        @Any
        @Delegate
        MultipleResultQueryUseCase<TodoId, ListTodos, TodoProjection, MultipleResult<TodoId, TodoProjection, TodoCheckable>, TodoCheckable> delegate;

        @Inject
        StubQueryUseCaseCaller stubQueryUseCaseCaller;

        @Override
        public MultipleResult<TodoId, TodoProjection, TodoCheckable> execute(final ListTodos input) throws QueryUseCaseException {
            Objects.requireNonNull(input);
            stubQueryUseCaseCaller.add("execute");
            return delegate.execute(input);
        }

        @Override
        public List<Permission<TodoId>> permissions() {
            stubQueryUseCaseCaller.add("permissions");
            return delegate.permissions();
        }
    }

    @Inject
    NoAudienceQueryUseCase noAudienceQueryUseCase;

    @Test
    void shouldFailWhenNoAudienceIsDefined() {
        assertThatThrownBy(() -> noAudienceQueryUseCase.execute(new ListTodos()))
                .isExactlyInstanceOf(QueryUseCaseException.class)
                .hasFieldOrPropertyWithValue("queryUseCaseExceptionCode", QueryUseCaseExceptionCode.FORBIDDEN)
                .cause()
                .isExactlyInstanceOf(UnauthorizedException.class);
        assertThat(stubQueryUseCaseCaller.called()).containsExactly("permissions", "permissions", "execute");
    }
}
