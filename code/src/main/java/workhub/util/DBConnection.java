package workhub.util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static Connection connection;

    public static synchronized Connection getConnection() throws SQLException, IOException {
        if (connection == null || connection.isClosed()) {
            Properties settings = PropertyUtil.settings();
            connection = DriverManager.getConnection(PropertyUtil.url(settings),
                    settings.getProperty("username"), settings.getProperty("password"));
        }
        return connection;
    }
}
