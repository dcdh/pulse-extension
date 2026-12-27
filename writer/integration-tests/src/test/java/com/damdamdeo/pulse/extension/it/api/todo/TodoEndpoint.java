package com.damdamdeo.pulse.extension.it.api.todo;

import com.damdamdeo.pulse.extension.core.*;
import com.damdamdeo.pulse.extension.core.command.CreateTodo;
import com.damdamdeo.pulse.extension.core.usecase.CreateTodoWriteUseCase;
import com.damdamdeo.pulse.extension.core.usecase.WriteUseCaseException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Objects;

@Path("/todos")
@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
@Produces(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class TodoEndpoint {

    private final CreateTodoWriteUseCase createTodoWriteUseCase;

    public TodoEndpoint(final CreateTodoWriteUseCase createTodoWriteUseCase) {
        this.createTodoWriteUseCase = Objects.requireNonNull(createTodoWriteUseCase);
    }

    @POST
    public Response createTodo(@FormParam("description") final Description description,
                               @FormParam("ownerId") final String ownerId) throws WriteUseCaseException {
        final CreateTodo command = new CreateTodo(description, new Owner(UserId.from(ownerId)));
        final TodoView todoView = createTodoWriteUseCase.execute(command).view();
        return Response.status(Response.Status.CREATED).entity(new TodoDTO(todoView)).build();
    }

    public record TodoDTO(String todoId, String description, Status status, boolean important, String ownerId) {

        public TodoDTO(final TodoView todoView) {
            this(todoView.todoId().id(), todoView.description().description(), todoView.status(), todoView.important(),
                    todoView.owner().id().id());
        }
    }
}
