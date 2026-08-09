package com.library.security;

import com.library.dto.UserPrincipal;
import com.library.exception.ForbiddenException;
import com.library.exception.UnauthorizedException;
import com.library.model.Role;
import com.library.util.HttpResponseUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Security Middleware / Handler Wrapper for JDK HttpServer.
 */
public class SecurityHandler implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(SecurityHandler.class);
    private final HttpHandler nextHandler;

    public SecurityHandler(HttpHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            // 1. Bypass authentication for public auth endpoints
            if (path.startsWith("/api/auth")) {
                nextHandler.handle(exchange);
                return;
            }

            // 2. Extract Authorization header
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new UnauthorizedException("Authentication token is missing or invalid. Format must be 'Bearer <token>'.");
            }

            String token = authHeader.substring(7);
            UserPrincipal principal = JwtUtil.validateToken(token);
            exchange.setAttribute("user", principal);

            // 3. Enforce Role-Based Access Control (RBAC)
            enforceRbac(path, method, principal.getRole());

            // 4. Proceed to target controller handler
            nextHandler.handle(exchange);

        } catch (UnauthorizedException e) {
            logger.warn("Authentication failed for path {}: {}", exchange.getRequestURI().getPath(), e.getMessage());
            HttpResponseUtil.sendError(exchange, 401, e.getMessage());
        } catch (ForbiddenException e) {
            logger.warn("Authorization denied for path {}: {}", exchange.getRequestURI().getPath(), e.getMessage());
            HttpResponseUtil.sendError(exchange, 403, e.getMessage());
        } catch (Exception e) {
            logger.error("Internal Server Error in SecurityHandler: {}", e.getMessage(), e);
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void enforceRbac(String path, String method, Role role) {
        // ADMIN-only endpoints
        boolean isBooksWrite = path.startsWith("/api/books") && ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method));
        boolean isMembersWriteOrAdmin = path.startsWith("/api/members") && !"GET".equalsIgnoreCase(method);
        boolean isReportsPath = path.startsWith("/api/reports");

        if (isBooksWrite || isMembersWriteOrAdmin || isReportsPath) {
            if (role != Role.ADMIN) {
                throw new ForbiddenException("Access Denied: Role '" + role + "' does not have permission to execute " + method + " " + path);
            }
        }

        // MEMBER or ADMIN endpoints
        boolean isBooksRead = path.startsWith("/api/books") && "GET".equalsIgnoreCase(method);
        boolean isBorrowPath = path.startsWith("/api/borrow");

        if (isBooksRead || isBorrowPath) {
            if (role != Role.MEMBER && role != Role.ADMIN) {
                throw new ForbiddenException("Access Denied: Role '" + role + "' is not permitted.");
            }
        }
    }
}
