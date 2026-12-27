package com.damdamdeo.pulse.extension.core;

import java.util.List;
import java.util.Objects;

public record TodoChecklistView(TodoChecklist todoChecklist,
                                List<String> actions) implements View<TodoChecklistId>, TodoChecklist {

    public TodoChecklistView {
        Objects.requireNonNull(todoChecklist);
        Objects.requireNonNull(actions);
    }

    @Override
    public TodoChecklistId todoChecklistId() {
        return todoChecklist.todoChecklistId();
    }

    @Override
    public Description description() {
        return todoChecklist.description();
    }

    @Override
    public ViewId<TodoChecklistId> id() {
        return ViewId.from(todoChecklist.todoChecklistId());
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
            return new TodoChecklistView(todoChecklist, List.of());
        }
    }
}
