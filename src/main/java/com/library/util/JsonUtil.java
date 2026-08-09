package com.library.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Utility class for JSON serialization and deserialization using Jackson.
 *
 * Educational Notes:
 * - ObjectMapper is the core Jackson class that converts Java objects to/from JSON.
 * - It is thread-safe and expensive to create, so we share a single instance.
 * - FAIL_ON_UNKNOWN_PROPERTIES = false means extra JSON fields won't cause errors.
 */
public class JsonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // Don't fail if JSON contains fields not in our Java class
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // Write dates as ISO strings instead of timestamps
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }

    /**
     * Convert a Java object to a JSON string.
     *
     * Example: Book object → {"title":"Clean Code","author":"Robert C. Martin",...}
     *
     * @param obj any Java object with getters
     * @return JSON string representation
     */
    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Error converting object to JSON: " + e.getMessage(), e);
        }
    }

    /**
     * Convert a JSON string to a Java object of the specified class.
     *
     * Example: {"title":"Clean Code"} → Book object
     *
     * @param json  the JSON string
     * @param clazz the target class (e.g., Book.class)
     * @return parsed Java object
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing JSON to " + clazz.getSimpleName() + ": " + e.getMessage(), e);
        }
    }
}
