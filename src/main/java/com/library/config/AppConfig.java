package com.library.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

/**
 * Centralized Configuration Manager.
 * Loads configuration properties with environment variable overrides:
 * Env Vars > db.properties > Default Fallbacks.
 */
public class AppConfig {

    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static final Properties properties = new Properties();

    static {
        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                properties.load(is);
                logger.info("Loaded configuration from db.properties");
            } else {
                logger.warn("db.properties not found on classpath, using environment variables and defaults.");
            }
        } catch (Exception e) {
            logger.error("Error reading db.properties: {}", e.getMessage(), e);
        }
    }

    public static String getDbUrl() {
        return getEnvOrProp("DB_URL", "db.url", "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String getDbUser() {
        return getEnvOrProp("DB_USER", "db.user", "root");
    }

    public static String getDbPassword() {
        return getEnvOrProp("DB_PASSWORD", "db.password", "yash2006");
    }

    public static String getDbDriver() {
        return getEnvOrProp("DB_DRIVER", "db.driver", "com.mysql.cj.jdbc.Driver");
    }

    public static int getServerPort() {
        String val = getEnvOrProp("SERVER_PORT", "server.port", "8080");
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 8080;
        }
    }

    public static double getFinePerDay() {
        String val = getEnvOrProp("FINE_PER_DAY", "fine.per.day", "2.00");
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return 2.00;
        }
    }

    public static String getJwtSecret() {
        return getEnvOrProp("JWT_SECRET", "jwt.secret", "library-management-system-super-secret-key-2026");
    }

    public static int getMaxPoolSize() {
        String val = getEnvOrProp("HIKARI_MAX_POOL_SIZE", "hikari.maximum.pool.size", "10");
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    public static int getMinIdle() {
        String val = getEnvOrProp("HIKARI_MIN_IDLE", "hikari.minimum.idle", "2");
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 2;
        }
    }

    private static String getEnvOrProp(String envKey, String propKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String sysProp = System.getProperty(propKey);
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        String propVal = properties.getProperty(propKey);
        if (propVal != null && !propVal.trim().isEmpty()) {
            return propVal.trim();
        }
        return defaultValue;
    }
}
