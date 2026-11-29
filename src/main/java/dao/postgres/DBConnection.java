package dao.postgres;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * The only place where JDBC connections are created.
 * Settings are read from the file "db.properties" in the working directory
 * (see db.properties.example); the file is not committed to Git.
 */
public final class DBConnection {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        String[] candidates = {"db.properties", "Logic/db.properties"};
        boolean loaded = false;
        for (String path : candidates) {
            try (InputStream in = new FileInputStream(path)) {
                props.load(in);
                loaded = true;
                break;
            } catch (IOException ignored) {
                // try the next location
            }
        }
        if (!loaded) {
            System.err.println("[DB] db.properties not found - using default settings.");
        }
        URL = props.getProperty("db.url", "jdbc:postgresql://localhost:5432/bakery_db");
        USER = props.getProperty("db.user", "postgres");
        PASSWORD = props.getProperty("db.password", "");
    }

    private DBConnection() {
        // utility class: no instances
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** The DAO interfaces do not declare exceptions, so DAO methods log the error and return a failure value. */
    static void logError(String method, SQLException e) {
        System.err.println("[DB] " + method + " failed: " + e.getMessage());
    }
}
