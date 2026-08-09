package com.library;

import com.library.controller.BookController;
import com.library.controller.BorrowController;
import com.library.controller.MemberController;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Application entry point — starts the HTTP server.
 *
 * Educational Notes:
 * - HttpServer is a lightweight HTTP server built into the JDK (com.sun.net.httpserver).
 * - createContext("/api/books", handler) maps a URL path to an HttpHandler implementation.
 * - setExecutor(threadPool) enables concurrent request handling — without it,
 *   the server processes requests sequentially on a single thread.
 * - server.start() is non-blocking — the server runs in background threads.
 *
 * Request Flow:
 *   Postman sends request to http://localhost:8080/api/books, /api/members, or /api/borrow
 *       ↓
 *   HttpServer receives the TCP connection
 *       ↓
 *   Matches path → delegates to Controller (BookController / MemberController / BorrowController)
 *       ↓
 *   Controller parses method/path → calls Service / DAOImpl
 *       ↓
 *   DAOImpl executes SQL via JDBC → MySQL
 *       ↓
 *   Result flows back: Domain Model → JsonUtil → JSON string → HTTP response → Postman
 */
public class Main {
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        // 1. Create an HttpServer bound to port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // 2. Register endpoint handlers (URL path → Controller)
        server.createContext("/api/books", new BookController());
        server.createContext("/api/members", new MemberController());
        server.createContext("/api/borrow", new BorrowController());

        // 3. Use a thread pool so multiple requests can be handled concurrently
        //    (10 threads can serve 10 simultaneous requests)
        server.setExecutor(Executors.newFixedThreadPool(10));

        // 4. Start the server (non-blocking — runs in background threads)
        server.start();

        System.out.println("==================================================");
        System.out.println("   Library Management System — HTTP Server");
        System.out.println("==================================================");
        System.out.println("   Server started on http://localhost:" + PORT);
        System.out.println("   Book API:    http://localhost:" + PORT + "/api/books");
        System.out.println("   Member API:  http://localhost:" + PORT + "/api/members");
        System.out.println("   Borrow API:  http://localhost:" + PORT + "/api/borrow");
        System.out.println("==================================================");
        System.out.println("   Press Ctrl+C to stop the server.");
        System.out.println("==================================================");
    }
}
