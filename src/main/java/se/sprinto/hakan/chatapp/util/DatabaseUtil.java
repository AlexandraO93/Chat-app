package se.sprinto.hakan.chatapp.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static DatabaseUtil instance;
    private static Properties properties;

    private DatabaseUtil() {
        properties = new Properties();

        try (InputStream input = ClassLoader.getSystemResourceAsStream("application.properties")) {
            if (input == null) {
                System.out.println("application.properties hittades inte");
                return;
            }
            properties.load(input);
        } catch (IOException e) {
            System.out.println("Fel vid laddning av properties: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static DatabaseUtil getInstance() {
        if (instance == null) {
            instance = new DatabaseUtil();
        }
        return instance;
    }

    private String getProperty(String key) {
        return properties.getProperty(key);
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(getProperty("db.url"), getProperty("db.user"), getProperty("db.password"));
        return connection;
    }

}
