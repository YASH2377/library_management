package com.library.controller;

import com.library.dto.AuthResponse;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.exception.UnauthorizedException;
import com.library.exception.ValidationException;
import com.library.service.AuthService;
import com.library.service.AuthServiceImpl;
import com.library.util.HttpResponseUtil;
import com.library.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * HTTP Controller for Authentication endpoints (/api/auth/register and /api/auth/login).
 */
public class AuthController implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController() {
        this.authService = new AuthServiceImpl();
    }

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            if ("POST".equalsIgnoreCase(method)) {
                if (path.equalsIgnoreCase("/api/auth/register")) {
                    handleRegister(exchange);
                    return;
                } else if (path.equalsIgnoreCase("/api/auth/login")) {
                    handleLogin(exchange);
                    return;
                }
            }

            HttpResponseUtil.sendError(exchange, 405, "Method Not Allowed: " + method + " for path " + path);
        } catch (UnauthorizedException e) {
            HttpResponseUtil.sendError(exchange, 401, e.getMessage());
        } catch (ValidationException e) {
            HttpResponseUtil.sendError(exchange, 400, e.getMessage(), e.getErrors());
        } catch (Exception e) {
            logger.error("Internal Server Error in AuthController: {}", e.getMessage(), e);
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        RegisterRequest request = JsonUtil.fromJson(requestBody, RegisterRequest.class);
        AuthResponse response = authService.register(request);
        HttpResponseUtil.sendResponse(exchange, 201, response);
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        LoginRequest request = JsonUtil.fromJson(requestBody, LoginRequest.class);
        AuthResponse response = authService.login(request);
        HttpResponseUtil.sendResponse(exchange, 200, response);
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
