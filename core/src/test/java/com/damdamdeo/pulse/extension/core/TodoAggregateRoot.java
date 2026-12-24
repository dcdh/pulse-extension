package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.command.*;
import com.damdamdeo.pulse.extension.core.event.*;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.spec.Checker;

import java.util.Objects;

public final class TodoAggregateRoot extends AggregateRoot<TodoId, TodoCheckable> implements Todo {

    public static final OwnedBy OWNED_BY_USER_1 = OwnedBy.from(UserId.USER_1);
    public static final OwnedBy OWNED_BY_USER_2 = OwnedBy.from(UserId.USER_2);
    public static final OwnedBy OWNED_BY_USER_3 = OwnedBy.from(UserId.USER_3);
    public static final OwnedBy OWNED_BY_USER_4 = OwnedBy.from(UserId.USER_4);
    public static final OwnedBy OWNED_BY_USER_5 = OwnedBy.from(UserId.USER_5);
    public static final OwnedBy OWNED_BY_USER_6 = OwnedBy.from(UserId.USER_6);
    public static final OwnedBy OWNED_BY_USER_7 = OwnedBy.from(UserId.USER_7);

    public static final BelongsTo BELONGS_TO_USER_1 = BelongsTo.from(UserId.USER_1);
    public static final BelongsTo BELONGS_TO_USER_2 = BelongsTo.from(UserId.USER_2);

    private static final String IMPORTANT = "IMPORTANT";

    private Description description;
    private Status status;
    private boolean important = false;
    private Owner owner;

    @Nullable
    private String nullableField;

    public TodoAggregateRoot(final TodoId id) {
        super(id);
    }

    public TodoAggregateRoot(final TodoId id,
                             final Description description,
                             final Status status,
                             boolean important,
                             final Owner owner) {
        super(id);
        this.description = Objects.requireNonNull(description);
        this.status = Objects.requireNonNull(status);
        this.important = important;
        this.owner = Objects.requireNonNull(owner);
    }

    @Override
    public Behavior<TodoId, TodoCheckable> behavior(final Behavior.BehaviorBuilder<TodoId, TodoCheckable> behaviorBuilder) {
        return behaviorBuilder
                .withCheckableProvider(new CheckableProvider<TodoCheckable>() {
                    @Override
                    public TodoCheckable provide() {
                        return TodoCheckable.from(TodoAggregateRoot.this);
                    }
                })
                .addCommandHandler(CreateTodo.class, new CommandHandler<TodoId, TodoCheckable, CreateTodo>() {

                    @Override
                    public void handle(final CreateTodo command, final ExecutionContext executionContext, final EventAppender<TodoId> eventAppender) {
                        eventAppender.append(new NewTodoCreated(command.description().description(), command.owner()));
                        if (description.description().startsWith(IMPORTANT)) {
                            eventAppender.append(new ClassifiedAsImportant());
                        }
                    }
                })
                .addCommandHandler(MarkTodoAsDone.class, new CommandHandler<TodoId, TodoCheckable, MarkTodoAsDone>() {

                    @Override
                    public void handle(final MarkTodoAsDone command, final ExecutionContext executionContext,
                                       final EventAppender<TodoId> eventAppender) {
                        eventAppender.append(new TodoMarkedAsDone());
                    }

                    @Override
                    public Checker<TodoCheckable> checker(final MarkTodoAsDone command) {
                        return TodoChecker.MARK_TODO_AS_DONE;
                    }
                })
                .addCommandHandler(FailTodo.class, new CommandHandler<TodoId, TodoCheckable, FailTodo>() {

                    @Override
                    public void handle(final FailTodo command, final ExecutionContext executionContext, final EventAppender<TodoId> eventAppender) {
                        throw new RuntimeException("Fail !");
                    }
                })
                .addCommandHandler(CommandWithoutOnEvent.class, new CommandHandler<TodoId, TodoCheckable, CommandWithoutOnEvent>() {

                    @Override
                    public void handle(final CommandWithoutOnEvent command, final ExecutionContext executionContext, final EventAppender<TodoId> eventAppender) {
                        eventAppender.append(new Missing());
                    }
                })
                .addCommandHandler(ArchiveTodo.class, new CommandHandler<TodoId, TodoCheckable, ArchiveTodo>() {

                    @Override
                    public void handle(final ArchiveTodo command, final ExecutionContext executionContext, final EventAppender<TodoId> eventAppender) {
                        eventAppender.append(new TodoArchived());
                    }
                })
                .addEventHandler(NewTodoCreated.class, new EventHandler<TodoId, NewTodoCreated>() {

                    @Override
                    public void on(final NewTodoCreated event, final ExecutedBy executedBy) {
                        description = new Description(event.description());
                        owner = event.owner();
                        status = Status.IN_PROGRESS;
                    }
                })
                .addEventHandler(TodoMarkedAsDone.class, new EventHandler<TodoId, TodoMarkedAsDone>() {

                    @Override
                    public void on(final TodoMarkedAsDone event, final ExecutedBy executedBy) {
                        status = Status.DONE;
                    }
                })
                .addEventHandler(ClassifiedAsImportant.class, new EventHandler<TodoId, ClassifiedAsImportant>() {

                    @Override
                    public void on(final ClassifiedAsImportant event, final ExecutedBy executedBy) {
                        important = true;
                    }
                })
                .addEventHandler(TodoArchived.class, new EventHandler<TodoId, TodoArchived>() {

                    @Override
                    public void on(final TodoArchived event, final ExecutedBy executedBy) {
                        status = Status.ARCHIVED;
                    }
                })
                .build();
    }

    @Override
    public BelongsTo belongsTo() {
        return BelongsTo.from(id.userId());
    }

    @Override
    public OwnedBy ownedBy() {
        return OwnedBy.from(id.userId());
    }

    @Override
    public TodoId todoId() {
        return id;
    }

    @Override
    public Description description() {
        return description;
    }

    @Override
    public Status status() {
        return status;
    }

    @Override
    public boolean important() {
        return important;
    }

    @Override
    public boolean isInProgress() {
        return Status.IN_PROGRESS.equals(status);
    }

    @Override
    public Owner owner() {
        return owner;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TodoAggregateRoot todo = (TodoAggregateRoot) o;
        return important == todo.important
                && Objects.equals(description, todo.description)
                && status == todo.status
                && Objects.equals(owner, todo.owner)
                && Objects.equals(nullableField, todo.nullableField);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), description, status, important, owner, nullableField);
    }

    @Override
    public String toString() {
        return "Todo{" +
                "description='" + description + '\'' +
                ", status=" + status +
                ", important=" + important +
                ", owner=" + owner +
                ", nullableField='" + nullableField + '\'' +
                '}';
    }

    @Override
    public TodoId id() {
        return id;
    }
}
