package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.exception.BookNotFoundException;
import com.library.model.Book;
import com.library.util.HttpResponseUtil;
import com.library.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * HTTP Controller for Book REST endpoints.
 * Implements HttpHandler to receive requests from the JDK HttpServer.
 *
 * Educational Notes:
 * - This class is the "Controller" in the Controller-DAO-Model architecture.
 * - It does NOT contain SQL or business logic — only HTTP request/response handling.
 * - The single handle() method receives ALL requests to /api/books and routes them
 *   based on HTTP method (GET, POST, PUT, DELETE) and path structure.
 *
 * Request Flow:
 *   Postman → HttpServer → BookController.handle() → BookDAOImpl → JDBC → MySQL
 *                                                                        ↓
 *   Postman ← JSON Response ← HttpResponseUtil ← BookController ← Book object
 */
public class BookController implements HttpHandler {

    private final BookDAO bookDAO = new BookDAOImpl();

    /**
     * Main entry point — called by HttpServer for every request to /api/books.
     * Routes to the appropriate handler method based on HTTP method and path.
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();      // GET, POST, PUT, DELETE
            String path = exchange.getRequestURI().getPath();  // /api/books or /api/books/5

            // Remove trailing slash for consistent matching
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            switch (method) {
                case "GET":
                    if (path.equals("/api/books")) {
                        handleGetAll(exchange);
                    } else {
                        Long id = extractId(path);
                        handleGetById(exchange, id);
                    }
                    break;

                case "POST":
                    handleCreate(exchange);
                    break;

                case "PUT":
                    Long updateId = extractId(path);
                    handleUpdate(exchange, updateId);
                    break;

                case "DELETE":
                    Long deleteId = extractId(path);
                    handleDelete(exchange, deleteId);
                    break;

                default:
                    HttpResponseUtil.sendError(exchange, 405, "Method Not Allowed: " + method);
            }
        } catch (BookNotFoundException e) {
            HttpResponseUtil.sendError(exchange, 404, e.getMessage());
        } catch (NumberFormatException e) {
            HttpResponseUtil.sendError(exchange, 400, "Invalid book ID format. ID must be a number.");
        } catch (Exception e) {
            System.err.println("Internal Server Error: " + e.getMessage());
            e.printStackTrace();
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    /**
     * GET /api/books — Retrieve all books from the database.
     */
    private void handleGetAll(HttpExchange exchange) throws IOException {
        List<Book> books = bookDAO.findAll();
        HttpResponseUtil.sendResponse(exchange, 200, books);
    }

    /**
     * GET /api/books/{id} — Retrieve a single book by its ID.
     * Throws BookNotFoundException if the ID doesn't exist.
     */
    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        Optional<Book> bookOpt = bookDAO.findById(id);
        Book book = bookOpt.orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, book);
    }

    /**
     * POST /api/books — Create a new book from the JSON request body.
     * Returns the saved book (with generated ID) and 201 Created status.
     */
    private void handleCreate(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        Book book = JsonUtil.fromJson(requestBody, Book.class);
        Book savedBook = bookDAO.save(book);
        HttpResponseUtil.sendResponse(exchange, 201, savedBook);
    }

    /**
     * PUT /api/books/{id} — Update an existing book with data from the JSON request body.
     * Throws BookNotFoundException if the ID doesn't exist.
     */
    private void handleUpdate(HttpExchange exchange, Long id) throws IOException {
        // First verify the book exists
        bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );

        String requestBody = readRequestBody(exchange);
        Book book = JsonUtil.fromJson(requestBody, Book.class);
        book.setId(id);  // Ensure the ID from the URL is used, not from the body

        bookDAO.update(book);
        // Fetch the updated book to return the latest state
        Book updatedBook = bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, updatedBook);
    }

    /**
     * DELETE /api/books/{id} — Delete a book by its ID.
     * Throws BookNotFoundException if the ID doesn't exist.
     */
    private void handleDelete(HttpExchange exchange, Long id) throws IOException {
        bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        bookDAO.deleteById(id);
        HttpResponseUtil.sendNoContent(exchange);
    }

    /**
     * Extract the numeric ID from the request path.
     * Example: "/api/books/5" → 5L
     *
     * @throws NumberFormatException if the path segment is not a valid number
     */
    private Long extractId(String path) {
        String[] segments = path.split("/");
        // Path: /api/books/{id} → segments = ["", "api", "books", "{id}"]
        String idStr = segments[segments.length - 1];
        return Long.parseLong(idStr);
    }

    /**
     * Read the full request body as a UTF-8 string.
     * The InputStream from HttpExchange must be fully consumed.
     */
    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
