package com.damdamdeo.pulse.extension.core;

import java.util.List;
import java.util.Objects;

public record TodoChecklistView(TodoChecklistId todoChecklistId,
                                Description description,
                                List<String> actions) implements View<TodoChecklistId> {

    public TodoChecklistView {
        Objects.requireNonNull(todoChecklistId);
        Objects.requireNonNull(description);
        Objects.requireNonNull(actions);
    }

    public TodoChecklistId todoChecklistId() {
        return todoChecklistId;
    }

    public Description description() {
        return description;
    }

    @Override
    public ViewId<TodoChecklistId> id() {
        return ViewId.from(todoChecklistId);
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    public static class Builder {

        private TodoChecklist todoChecklist;

        public Builder with(final TodoChecklist todoChecklist) {
            this.todoChecklist = Objects.requireNonNull(todoChecklist);
            return this;
        }

        public TodoChecklistView build() {
            Objects.requireNonNull(todoChecklist);
            return new TodoChecklistView(todoChecklist.todoChecklistId(), todoChecklist.description(), List.of());
        }
    }
}
