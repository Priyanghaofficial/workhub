package workhub.util;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class PropertyUtil {
    static Properties settings() throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of("db.properties"))) {
            properties.load(reader);
        }
        return properties;
    }

    public static String getPropertyString() throws IOException {
        return url(settings());
    }

    static String url(Properties settings) {
        return "jdbc:mysql://" + settings.getProperty("hostname") + ":"
                + settings.getProperty("port") + "/" + settings.getProperty("database");
    }
}
