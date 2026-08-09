package com.library.util;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized utility class for sending HTTP responses and JSON error payloads.
 */
public class HttpResponseUtil {

    public static void sendResponse(HttpExchange exchange, int statusCode, Object body) throws IOException {
        String jsonResponse = JsonUtil.toJson(body);
        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    public static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        sendError(exchange, statusCode, message, Map.of());
    }

    public static void sendError(HttpExchange exchange, int statusCode, String message, Map<String, String> errors) throws IOException {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("status", statusCode);
        errorResponse.put("message", message);
        errorResponse.put("errors", errors != null ? errors : Map.of());

        sendResponse(exchange, statusCode, errorResponse);
    }

    public static void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
        exchange.getResponseBody().close();
    }
}
