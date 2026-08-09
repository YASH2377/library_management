package com.library.util;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Utility class for sending HTTP responses with JSON content.
 *
 * Educational Notes:
 * - HttpExchange is the JDK's representation of an HTTP request/response pair.
 * - sendResponseHeaders(statusCode, contentLength) MUST be called before writing the body.
 * - We always set Content-Type: application/json since this is a REST API.
 * - The OutputStream must be closed after writing to signal response completion.
 */
public class HttpResponseUtil {

    /**
     * Send a JSON response with the given status code and body object.
     * The body is automatically serialized to JSON.
     *
     * @param exchange   the HttpExchange from the handler
     * @param statusCode HTTP status code (e.g., 200, 201, 404)
     * @param body       Java object to serialize as JSON response body
     */
    public static void sendResponse(HttpExchange exchange, int statusCode, Object body) throws IOException {
        String jsonResponse = JsonUtil.toJson(body);
        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    /**
     * Send a JSON error response with a standard error format.
     * Format: {"status": 404, "message": "Book not found with ID: 99"}
     *
     * @param exchange   the HttpExchange from the handler
     * @param statusCode HTTP status code (e.g., 400, 404, 500)
     * @param message    human-readable error description
     */
    public static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        Map<String, Object> errorResponse = Map.of(
            "status", statusCode,
            "message", message
        );
        sendResponse(exchange, statusCode, errorResponse);
    }

    /**
     * Send a 204 No Content response (used for successful DELETE operations).
     *
     * @param exchange the HttpExchange from the handler
     */
    public static void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
        exchange.getResponseBody().close();
    }
}
