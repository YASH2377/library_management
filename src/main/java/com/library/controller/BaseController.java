package com.library.controller;

import com.library.exception.InvalidQueryParamException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Abstract Base Controller for HTTP Handlers.
 * Centralizes request parsing, query validation, and body reading helper methods.
 */
public abstract class BaseController implements HttpHandler {

    protected Long extractId(String path) {
        String[] segments = path.split("/");
        String idStr = segments[segments.length - 1];
        return Long.parseLong(idStr);
    }

    protected Long extractIdFromHistoryPath(String path, String suffix) {
        String base = path.substring(0, path.length() - suffix.length());
        String[] segments = base.split("/");
        return Long.parseLong(segments[segments.length - 1]);
    }

    protected int parsePositiveInt(String valStr, int defaultVal, String paramName) {
        if (valStr == null || valStr.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            int val = Integer.parseInt(valStr);
            if (val <= 0) {
                throw new InvalidQueryParamException("Query parameter '" + paramName + "' must be greater than zero.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidQueryParamException("Invalid number format for query parameter '" + paramName + "': " + valStr);
        }
    }

    protected String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
