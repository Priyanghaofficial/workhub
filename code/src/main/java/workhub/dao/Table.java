package workhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.Function;
import workhub.entity.Entity;

public record Table<T extends Entity>(String name, String id, String columns,
                               RowReader<T> read, Function<T, Object[]> values) {
    interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }
}
