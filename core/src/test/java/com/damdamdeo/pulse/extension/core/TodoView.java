package com.damdamdeo.pulse.extension.core;

import java.util.List;
import java.util.Objects;

public record TodoView(TodoId todoId,
                       Description description,
                       Status status,
                       Boolean important,
                       Boolean isInProgress,
                       Owner owner,
                       List<String> actions) implements View<TodoId> {

    public TodoView {
        Objects.requireNonNull(todoId);
        Objects.requireNonNull(description);
        Objects.requireNonNull(status);
        Objects.requireNonNull(important);
        Objects.requireNonNull(isInProgress);
        Objects.requireNonNull(owner);
        Objects.requireNonNull(actions);
    }

    @Override
    public ViewId<TodoId> id() {
        return ViewId.from(todoId());
    }

    public TodoId todoId() {
        return todoId;
    }

    public Description description() {
        return description;
    }

    public Status status() {
        return status;
    }

    public Boolean important() {
        return important;
    }

    public Boolean isInProgress() {
        return isInProgress;
    }

    public Owner owner() {
        return owner;
    }

    @Override
    public List<String> actions() {
        return actions;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public static class Builder {

        private Todo todo;

        public Builder with(final Todo todo) {
            this.todo = Objects.requireNonNull(todo);
            return this;
        }

        public TodoView build(final ExecutionContext executionContext) {
            Objects.requireNonNull(executionContext);
            Objects.requireNonNull(todo);
            return new TodoView(todo.todoId(),
                    todo.description(),
                    todo.status(),
                    todo.important(),
                    todo.isInProgress(),
                    todo.owner(),
                    ActionsBehavior.<TodoCheckable>newBuilder()
                            .withCheckableProvider(new CheckableProvider<TodoCheckable>() {

                                @Override
                                public TodoCheckable provide() {
                                    return TodoCheckable.from(todo);
                                }
                            })
                            .addChecker(TodoChecker.MARK_TODO_AS_DONE)
                            .build()
                            .actions(executionContext));
        }
    }
}
