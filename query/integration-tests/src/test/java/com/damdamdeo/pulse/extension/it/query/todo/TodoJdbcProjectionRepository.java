package com.damdamdeo.pulse.extension.it.query.todo;

import com.damdamdeo.pulse.extension.core.TodoId;
import com.damdamdeo.pulse.extension.core.query.TodoEntity;
import com.damdamdeo.pulse.extension.core.query.TodoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
@Transactional
public class TodoJdbcProjectionRepository implements TodoRepository {

    @Inject
    DataSource dataSource;

    @Inject
    ObjectMapper objectMapper;

    @Override
    public void store(final TodoEntity todoEntity) {
        Objects.requireNonNull(todoEntity);
        // language=sql
        final String sql = """
                INSERT INTO todo (todo_id, payload)
                VALUES (?, CAST(? AS JSONB))
                ON CONFLICT (todo_id) DO UPDATE SET projection = EXCLUDED.projection
                """;
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, todoEntity.todoId().id());
            statement.setString(2, objectMapper.writeValueAsString(todoEntity));
            statement.executeUpdate();
        } catch (final SQLException | JacksonException exception) {
            throw new IllegalStateException("Unable to store Todo projection", exception);
        }
    }

    @Override
    public TodoEntity getByTodoId(final TodoId todoId) {
        Objects.requireNonNull(todoId);
        // language=sql
        final String sql = "SELECT projection FROM todo WHERE todo_id = ?";
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, todoId.id());
            try (final ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? readProjection(resultSet) : null;
            }
        } catch (final SQLException | JacksonException exception) {
            throw new IllegalStateException("Unable to retrieve Todo projection", exception);
        }
    }

    @Override
    public Collection<TodoEntity> findAll() {
        // language=sql
        final String sql = "SELECT projection FROM todo ORDER BY todo_id";
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement(sql);
             final ResultSet resultSet = statement.executeQuery()) {
            final List<TodoEntity> projections = new ArrayList<>();
            while (resultSet.next()) {
                projections.add(readProjection(resultSet));
            }
            return List.copyOf(projections);
        } catch (final SQLException | JacksonException exception) {
            throw new IllegalStateException("Unable to list Todo projections", exception);
        }
    }

    private TodoEntity readProjection(final ResultSet resultSet) throws SQLException, JacksonException {
        return objectMapper.readValue(resultSet.getString("entity"), TodoEntity.class);
    }

}
