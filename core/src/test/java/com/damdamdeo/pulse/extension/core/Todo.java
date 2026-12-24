package com.damdamdeo.pulse.extension.core;

public interface Todo extends AvailableActions<TodoCheckable>, View {

    TodoId todoId();

    Description description();

    Status status();

    boolean important();

    boolean isInProgress();

    Owner owner();

    default ActionsBehavior<TodoCheckable> actionBehavior() {
        return ActionsBehavior.<TodoCheckable>newBuilder()
                .withCheckableProvider(new CheckableProvider<TodoCheckable>() {
                    @Override
                    public TodoCheckable provide() {
                        return TodoCheckable.from(Todo.this);
                    }
                })
                .addChecker(TodoChecker.MARK_TODO_AS_DONE)
                .build();
    }
}
