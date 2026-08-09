package com.library;

import com.library.config.AppConfig;
import com.library.controller.AuthController;
import com.library.controller.BookController;
import com.library.controller.BorrowController;
import com.library.controller.MemberController;
import com.library.controller.ReportController;
import com.library.security.SecurityHandler;
import com.library.util.HttpResponseUtil;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Application entry point — starts the HTTP server with Authentication & RBAC middleware.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        int port = AppConfig.getServerPort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // 1. Root context handler (handles /, /api, and fallback for unknown URLs)
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.equals("/api") || path.equals("/api/")) {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("name", "Library Management System API");
                info.put("version", "1.0");
                info.put("status", "UP");
                Map<String, String> endpoints = new LinkedHashMap<>();
                endpoints.put("auth", "/api/auth/login, /api/auth/register");
                endpoints.put("books", "/api/books");
                endpoints.put("members", "/api/members");
                endpoints.put("borrow", "/api/borrow");
                endpoints.put("reports", "/api/reports");
                info.put("endpoints", endpoints);
                HttpResponseUtil.sendResponse(exchange, 200, info);
            } else {
                HttpResponseUtil.sendError(exchange, 404, "Endpoint not found: " + path + ". Valid prefixes: /api/auth, /api/books, /api/members, /api/borrow, /api/reports");
            }
        });

        // 2. Register API endpoint handlers wrapped with SecurityHandler middleware
        server.createContext("/api/auth", new SecurityHandler(new AuthController()));
        server.createContext("/api/books", new SecurityHandler(new BookController()));
        server.createContext("/api/members", new SecurityHandler(new MemberController()));
        server.createContext("/api/borrow", new SecurityHandler(new BorrowController()));
        server.createContext("/api/reports", new SecurityHandler(new ReportController()));

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("==================================================");
        System.out.println("   Library Management System — HTTP Server");
        System.out.println("==================================================");
        System.out.println("   Server started on http://localhost:" + port);
        System.out.println("   Auth API:    http://localhost:" + port + "/api/auth");
        System.out.println("   Book API:    http://localhost:" + port + "/api/books");
        System.out.println("   Member API:  http://localhost:" + port + "/api/members");
        System.out.println("   Borrow API:  http://localhost:" + port + "/api/borrow");
        System.out.println("   Report API:  http://localhost:" + port + "/api/reports");
        System.out.println("==================================================");
        System.out.println("   Press Ctrl+C to stop the server.");
        System.out.println("==================================================");
    }
}
