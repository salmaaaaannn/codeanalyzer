package com.codeguard.config;

import com.codeguard.exception.DatabaseException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thread-safe Database Connection Manager.
 * Loads configuration from environment variables, local files, or classpath properties.
 * Creates fresh Connection instances per request to avoid static shared connection leaks.
 */
public class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/codeguard_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static int timeoutSeconds = 5;

    static {
        loadConfiguration();
    }

    private DBConnection() {
        // Utility / Factory class
    }

    /**
     * Loads database credentials from environment variables or property files.
     */
    public static synchronized void loadConfiguration() {
        Properties properties = new Properties();

        // 1. Try loading from working directory application.properties
        File localFile = new File("application.properties");
        if (localFile.exists()) {
            try (InputStream input = new FileInputStream(localFile)) {
                properties.load(input);
                LOGGER.info("Loaded database configuration from local application.properties");
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Failed to read local application.properties", e);
            }
        } else {
            // 2. Try loading from classpath
            try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
                if (input != null) {
                    properties.load(input);
                    LOGGER.info("Loaded database configuration from classpath application.properties");
                }
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Failed to read classpath application.properties", e);
            }
        }

        // 3. Environment variables take highest precedence
        String envUrl = System.getenv("DB_URL");
        if (envUrl == null || envUrl.isBlank()) {
            envUrl = System.getenv("CODEGUARD_DB_URL");
        }

        String envUser = System.getenv("DB_USERNAME");
        if (envUser == null || envUser.isBlank()) {
            envUser = System.getenv("CODEGUARD_DB_USER");
        }

        String envPassword = System.getenv("DB_PASSWORD");
        if (envPassword == null) {
            envPassword = System.getenv("CODEGUARD_DB_PASSWORD");
        }

        dbUrl = (envUrl != null && !envUrl.isBlank()) ? envUrl :
                properties.getProperty("db.url", DEFAULT_URL);

        dbUser = (envUser != null && !envUser.isBlank()) ? envUser :
                properties.getProperty("db.username", DEFAULT_USER);

        dbPassword = (envPassword != null) ? envPassword :
                properties.getProperty("db.password", DEFAULT_PASSWORD);

        String timeoutProp = properties.getProperty("db.timeout");
        if (timeoutProp != null && !timeoutProp.isBlank()) {
            try {
                timeoutSeconds = Integer.parseInt(timeoutProp.trim());
            } catch (NumberFormatException ignored) {
                timeoutSeconds = 5;
            }
        }
    }

    /**
     * Allows test suites and configurations to programmatically specify connection parameters.
     */
    public static synchronized void setCustomConfig(String url, String user, String password) {
        dbUrl = url;
        dbUser = user;
        dbPassword = password;
    }

    /**
     * Resets the configuration back to standard defaults and properties.
     */
    public static synchronized void resetToDefaultConfig() {
        loadConfiguration();
    }

    /**
     * Obtains a new JDBC database connection.
     * Callers must close the returned connection using try-with-resources.
     *
     * @return a new active java.sql.Connection
     * @throws DatabaseException if connection cannot be established
     */
    public static Connection getConnection() throws DatabaseException {
        try {
            DriverManager.setLoginTimeout(timeoutSeconds);
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } catch (SQLException e) {
            String sanitizedUrl = sanitizeUrl(dbUrl);
            LOGGER.log(Level.SEVERE, "Failed to establish database connection to: " + sanitizedUrl, e);
            throw new DatabaseException(
                    "Unable to connect to the database (" + sanitizedUrl + "). " +
                    "Please verify MySQL is running and configuration is correct.", e);
        }
    }

    /**
     * Checks if the database is currently accessible without throwing an exception.
     *
     * @return true if connection can be established and verified
     */
    public static boolean isAvailable() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(timeoutSeconds);
        } catch (Exception e) {
            return false;
        }
    }

    public static String getDbUrl() {
        return dbUrl;
    }

    public static String getDbUser() {
        return dbUser;
    }

    /**
     * Strips credentials from URLs if present before logging or displaying.
     */
    private static String sanitizeUrl(String url) {
        if (url == null) return "null";
        return url.replaceAll("(?i)(password=)[^&;]*", "$1*****");
    }
}
