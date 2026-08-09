package com.library;

import com.library.controller.AuthController;
import com.library.controller.BookController;
import com.library.controller.BorrowController;
import com.library.controller.MemberController;
import com.library.security.SecurityHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Application entry point — starts the HTTP server with Authentication & RBAC middleware.
 */
public class Main {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Register endpoint handlers wrapped with SecurityHandler middleware
        server.createContext("/api/auth", new SecurityHandler(new AuthController()));
        server.createContext("/api/books", new SecurityHandler(new BookController()));
        server.createContext("/api/members", new SecurityHandler(new MemberController()));
        server.createContext("/api/borrow", new SecurityHandler(new BorrowController()));

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("==================================================");
        System.out.println("   Library Management System — HTTP Server");
        System.out.println("==================================================");
        System.out.println("   Server started on http://localhost:" + PORT);
        System.out.println("   Auth API:    http://localhost:" + PORT + "/api/auth");
        System.out.println("   Book API:    http://localhost:" + PORT + "/api/books");
        System.out.println("   Member API:  http://localhost:" + PORT + "/api/members");
        System.out.println("   Borrow API:  http://localhost:" + PORT + "/api/borrow");
        System.out.println("==================================================");
        System.out.println("   Press Ctrl+C to stop the server.");
        System.out.println("==================================================");
    }
}
