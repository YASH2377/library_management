package com.library.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DatabaseConnection is a utility class responsible for creating database connections.
 * 
 * Key Concepts Explained:
 * 1. Static Initializer (static { ... }): Runs ONCE when the class is loaded into memory.
 *    We load the db.properties configuration file and register the MySQL JDBC driver here.
 * 2. ClassLoader.getResourceAsStream(): Reads files from the classpath (src/main/resources).
 * 3. DriverManager.getConnection(): Establishes a socket connection to MySQL using the URL,
 *    username, and password from db.properties.
 */
public class DatabaseConnection {

    private static final Properties properties = new Properties();

    static {
        // Load database configuration properties file from resources folder
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find db.properties file in resources folder.");
            }
            properties.load(input);

            // Register the MySQL JDBC Driver
            Class.forName(properties.getProperty("db.driver"));
        } catch (Exception e) {
            throw new RuntimeException("Error initializing database configuration: " + e.getMessage(), e);
        }
    }

    /**
     * Obtains a new active connection to the MySQL database.
     * The caller is responsible for closing this connection (ideally using try-with-resources).
     * 
     * @return java.sql.Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            properties.getProperty("db.url"),
            properties.getProperty("db.user"),
            properties.getProperty("db.password")
        );
    }
}
