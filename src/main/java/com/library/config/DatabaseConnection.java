package com.library.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Enterprise Database Connection Manager using HikariCP Connection Pooling.
 *
 * Educational Concepts:
 * 1. HikariCP Connection Pool: Avoids overhead of creating a new TCP socket connection for every query.
 * 2. Automatic Recycling: Connections are returned to pool upon closing (try-with-resources).
 * 3. Configuration Management: Connection settings are dynamically supplied via AppConfig.
 */
public class DatabaseConnection {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static final HikariDataSource dataSource;

    static {
        try {
            HikariConfig config = new HikariConfig();
            config.setDriverClassName(AppConfig.getDbDriver());
            config.setJdbcUrl(AppConfig.getDbUrl());
            config.setUsername(AppConfig.getDbUser());
            config.setPassword(AppConfig.getDbPassword());

            config.setMaximumPoolSize(AppConfig.getMaxPoolSize());
            config.setMinimumIdle(AppConfig.getMinIdle());
            config.setIdleTimeout(300000);
            config.setConnectionTimeout(30000);

            // MySQL performance optimizations for HikariCP
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            dataSource = new HikariDataSource(config);
            logger.info("HikariCP connection pool initialized successfully. MaxPoolSize={}, MinIdle={}",
                    AppConfig.getMaxPoolSize(), AppConfig.getMinIdle());
        } catch (Exception e) {
            logger.error("Failed to initialize HikariCP connection pool: {}", e.getMessage(), e);
            throw new RuntimeException("Error initializing database pool: " + e.getMessage(), e);
        }
    }

    /**
     * Borrows an active Connection from the HikariCP connection pool.
     * Must be closed via try-with-resources to return connection back to the pool.
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Gracefully shuts down the HikariCP connection pool.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("HikariCP connection pool shutdown completed.");
        }
    }
}
