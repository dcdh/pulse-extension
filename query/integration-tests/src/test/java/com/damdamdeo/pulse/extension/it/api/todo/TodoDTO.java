package com.damdamdeo.pulse.extension.it.api.todo;

import com.damdamdeo.pulse.extension.core.Description;
import com.damdamdeo.pulse.extension.core.Status;
import com.damdamdeo.pulse.extension.core.TodoView;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.util.StdConverter;

public record TodoDTO(String todoId,
                      @JsonSerialize(converter = DescriptionToString.class)
                      @JsonDeserialize(converter = StringToDescription.class)
                      Description description,
                      Status status,
                      boolean important,
                      boolean inProgress,
                      String ownerId) {

    public TodoDTO(final TodoView todoView) {
        this(todoView.todoId().id(), todoView.description(), todoView.status(), todoView.important(),
                todoView.isInProgress(), todoView.owner().id().id());
    }

    public static class DescriptionToString extends StdConverter<Description, String> {

        @Override
        public String convert(final Description value) {
            return value.description();
        }
    }

    public static class StringToDescription extends StdConverter<String, Description> {

        @Override
        public Description convert(final String value) {
            return new Description(value);
        }
    }
}
