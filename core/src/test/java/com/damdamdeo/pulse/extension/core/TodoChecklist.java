package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.command.AddNewTodoItem;
import com.damdamdeo.pulse.extension.core.event.EventAppender;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.event.TodoItemAdded;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;

import java.util.Objects;

public final class TodoChecklist extends AggregateRoot<TodoChecklistId, TodoChecklistCheckable> implements AvailableActions<TodoChecklistCheckable> {

    public static final BelongsTo BELONGS_TO_USER_1_TODO_1 = BelongsTo.from(TodoId.USER_1_TODO_1);
    public static final BelongsTo BELONGS_TO_USER_2_TODO_1 = BelongsTo.from(TodoId.USER_2_TODO_1);

    private String description;

    public TodoChecklist(final TodoChecklistId todoChecklistId) {
        super(todoChecklistId);
    }

    public TodoChecklist(final TodoChecklistId todoChecklistId,
                         final String description) {
        super(todoChecklistId);
        this.description = Objects.requireNonNull(description);
    }

    @Override
    public Behavior<TodoChecklistId, TodoChecklistCheckable> behavior(final Behavior.BehaviorBuilder<TodoChecklistId, TodoChecklistCheckable> behaviorBuilder) {
        return behaviorBuilder
                .withCheckableProvider(new CheckableProvider<TodoChecklistCheckable>() {

                    @Override
                    public TodoChecklistCheckable provide() {
                        return TodoChecklistCheckable.from(TodoChecklist.this);
                    }
                })
                .addCommandHandler(AddNewTodoItem.class, new CommandHandler<TodoChecklistId, TodoChecklistCheckable, AddNewTodoItem>() {

                    @Override
                    public void handle(final AddNewTodoItem command, final ExecutionContext executionContext, final EventAppender<TodoChecklistId> eventAppender) {
                        eventAppender.append(new TodoItemAdded(command.description()));
                    }
                })
                .addEventHandler(TodoItemAdded.class, new EventHandler<TodoChecklistId, TodoItemAdded>() {

                    @Override
                    public void on(final TodoItemAdded event, final ExecutedBy executedBy) {
                        description = event.description();
                    }
                })
                .build();
    }

    public String description() {
        return description;
    }

    @Override
    public TodoChecklistId id() {
        return id;
    }

    @Override
    public BelongsTo belongsTo() {
        return BelongsTo.from(id.todoId());
    }

    @Override
    public OwnedBy ownedBy() {
        return OwnedBy.from(id.todoId().userId());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TodoChecklist that = (TodoChecklist) o;
        return Objects.equals(id, that.id)
                && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, description);
    }

    @Override
    public String toString() {
        return "TodoChecklist{" +
                ", description='" + description + '\'' +
                ", id=" + id +
                '}';
    }

    @Override
    public ActionsBehavior<TodoChecklistCheckable> actionBehavior() {
        return ActionsBehavior.<TodoChecklistCheckable>newBuilder()
                .withCheckableProvider(new CheckableProvider<TodoChecklistCheckable>() {
                    @Override
                    public TodoChecklistCheckable provide() {
                        return TodoChecklistCheckable.from(TodoChecklist.this);
                    }
                })
                .build();
    }
}
