package com.damdamdeo.pulse.extension.core.query;

import com.damdamdeo.pulse.extension.core.*;

import java.util.List;
import java.util.Objects;

public record TodoProjection(ProjectionId<TodoId> projectionId,
                             Description description,
                             Status status,
                             boolean important,
                             List<TodoChecklistProjection> checklist,
                             Owner owner,
                             List<String> actions) implements Projection<TodoId>, Todo {

    public TodoProjection {
        Objects.requireNonNull(projectionId);
        Objects.requireNonNull(description);
        Objects.requireNonNull(status);
        Objects.requireNonNull(checklist);
        Objects.requireNonNull(owner);
    }

    @Override
    public TodoId todoId() {
        return projectionId.linkTo();
    }

    @Override
    public boolean isInProgress() {
        return Status.IN_PROGRESS.equals(status);
    }

    @Override
    public ProjectionId<TodoId> id() {
        return projectionId;
    }

    @Override
    public List<String> actions() {
        return actions;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public static class Builder {

        private TodoEntity todoEntity;

        public Builder with(final TodoEntity todoEntity) {
            this.todoEntity = Objects.requireNonNull(todoEntity);
            return this;
        }

        public TodoProjection build(final ExecutionContext executionContext) {
            Objects.requireNonNull(executionContext);
            Objects.requireNonNull(todoEntity);
            return new TodoProjection(
                    ProjectionId.from(todoEntity.todoId()),
                    todoEntity.description(),
                    todoEntity.status(),
                    todoEntity.important(),
                    todoEntity.checklist().stream()
                            .map(checklistEntity -> new TodoChecklistProjection(
                                    checklistEntity.todoChecklistId(),
                                    checklistEntity.description(),
                                    List.of() // no actions but can add for sample - ActionsBehavior should be called
                            ))
                            .toList(),
                    todoEntity.owner(),
                    ActionsBehavior.<TodoCheckable>newBuilder()
                            .withCheckableProvider(new CheckableProvider<TodoCheckable>() {

                                @Override
                                public TodoCheckable provide() {
                                    return TodoCheckable.from(todoEntity);
                                }
                            })
                            .addChecker(TodoChecker.MARK_TODO_AS_DONE)
                            .build()
                            .actions(executionContext)
            );
        }

    }
}
