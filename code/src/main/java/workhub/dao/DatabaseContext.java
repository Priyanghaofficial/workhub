package workhub.dao;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Supplier;
import workhub.entity.Entity;
import workhub.exception.WorkHubDataException;
import workhub.util.DBConnection;

public class DatabaseContext {
    private static Connection active;

    private interface SqlAction<R> {
        R run(Connection connection) throws SQLException;
    }

    private static synchronized <R> R execute(SqlAction<R> action) {
        try {
            if (active != null) return action.run(active);
            try (Connection connection = DBConnection.getConnection()) {
                return action.run(connection);
            }
        } catch (SQLException | IOException e) {
            throw new WorkHubDataException("Database error: " + e.getMessage(), e);
        }
    }

    private static <R> R transaction(Supplier<R> action) {
        return execute(connection -> {
            if (active != null) return action.get();
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            connection.setAutoCommit(false);
            active = connection;
            try {
                R result = action.get();
                connection.commit();
                return result;
            } catch (RuntimeException | SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                active = null;
            }
        });
    }

    public void verifyConnection() {
        execute(connection -> {
            if (!connection.isValid(5)) throw new SQLException("Connection could not be verified.");
            return null;
        });
    }

    public <T extends Entity> Store<T> store(Table<T> table) {
        return new JdbcStore<>(table);
    }

    private static class JdbcStore<T extends Entity> implements Store<T> {
        private final Table<T> table;
        private final String select;
        private final String insert;
        private final String update;
        private final String delete;

        JdbcStore(Table<T> table) {
            this.table = table;
            StringJoiner placeholders = new StringJoiner(", ");
            StringJoiner assignments = new StringJoiner(", ");
            for (String column : table.columns().split(", ")) {
                placeholders.add("?");
                assignments.add(column + " = ?");
            }
            select = "select " + table.id() + ", " + table.columns() + " from " + table.name();
            insert = "insert into " + table.name() + " (" + table.columns() + ") values (" + placeholders + ")";
            update = "update " + table.name() + " set " + assignments + " where " + table.id() + " = ?";
            delete = "delete from " + table.name() + " where " + table.id() + " = ?";
        }

        public T find(int id) {
            return execute(connection -> {
                try (PreparedStatement statement = connection.prepareStatement(select + " where " + table.id() + " = ?")) {
                    statement.setInt(1, id);
                    try (ResultSet rows = statement.executeQuery()) {
                        return rows.next() ? table.read().read(rows) : null;
                    }
                }
            });
        }

        public List<T> all() {
            return execute(connection -> {
                List<T> result = new ArrayList<>();
                try (PreparedStatement statement = connection.prepareStatement(select + " order by " + table.id());
                     ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) result.add(table.read().read(rows));
                }
                return result;
            });
        }

        public T add(T item) {
            return execute(connection -> {
                try (PreparedStatement statement = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                    bind(statement, table.values().apply(item));
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("No generated ID was returned.");
                        item.setId(keys.getInt(1));
                    }
                    return item;
                }
            });
        }

        public void update(T item) {
            execute(connection -> {
                try (PreparedStatement statement = connection.prepareStatement(update)) {
                    Object[] values = table.values().apply(item);
                    bind(statement, values);
                    statement.setInt(values.length + 1, item.getId());
                    statement.executeUpdate();
                }
                return null;
            });
        }

        public void delete(int id) {
            execute(connection -> {
                try (PreparedStatement statement = connection.prepareStatement(delete)) {
                    statement.setInt(1, id);
                    statement.executeUpdate();
                }
                return null;
            });
        }

        private void bind(PreparedStatement statement, Object[] values) throws SQLException {
            for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
        }

        public <R> R transaction(Supplier<R> action) {
            return DatabaseContext.transaction(action);
        }
    }
}
