package com.damdamdeo.pulse.extension.core;

import java.util.List;
import java.util.Objects;

public record TodoView(Todo todo, List<String> actions) implements View<TodoId>, Todo {

    public TodoView {
        Objects.requireNonNull(todo);
        Objects.requireNonNull(actions);
    }

    @Override
    public ViewId<TodoId> id() {
        return ViewId.from(todoId());
    }

    @Override
    public TodoId todoId() {
        return todo.todoId();
    }

    @Override
    public Description description() {
        return todo.description();
    }

    @Override
    public Status status() {
        return todo.status();
    }

    @Override
    public boolean important() {
        return todo.important();
    }

    @Override
    public boolean isInProgress() {
        return todo.isInProgress();
    }

    @Override
    public Owner owner() {
        return todo.owner();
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
            return new TodoView(todo, ActionsBehavior.<TodoCheckable>newBuilder()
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
