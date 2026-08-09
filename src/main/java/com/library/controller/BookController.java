package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.dto.PageResponse;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.exception.InvalidQueryParamException;
import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.util.HttpQueryUtil;
import com.library.util.HttpResponseUtil;
import com.library.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * HTTP Controller for Book REST endpoints.
 * Handles /api/books, /api/books/{id}, and /api/books/search.
 */
public class BookController implements HttpHandler {

    private final BookDAO bookDAO = new BookDAOImpl();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            switch (method) {
                case "GET":
                    if (path.equals("/api/books/search")) {
                        handleSearch(exchange);
                    } else if (path.equals("/api/books")) {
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
        } catch (DuplicateIsbnException e) {
            HttpResponseUtil.sendError(exchange, 409, e.getMessage());
        } catch (ValidationException e) {
            HttpResponseUtil.sendError(exchange, 400, e.getMessage(), e.getErrors());
        } catch (InvalidQueryParamException | NumberFormatException e) {
            HttpResponseUtil.sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            System.err.println("Internal Server Error in BookController: " + e.getMessage());
            e.printStackTrace();
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void handleGetAll(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = HttpQueryUtil.parseQueryParams(exchange.getRequestURI());
        int page = parsePositiveInt(queryParams.get("page"), 1, "page");
        int size = parsePositiveInt(queryParams.get("size"), 10, "size");
        String sort = queryParams.getOrDefault("sort", "id");
        String order = queryParams.getOrDefault("order", "asc");

        PageResponse<Book> response = bookDAO.findAll(page, size, sort, order);
        HttpResponseUtil.sendResponse(exchange, 200, response);
    }

    private void handleSearch(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = HttpQueryUtil.parseQueryParams(exchange.getRequestURI());
        String title = queryParams.get("title");
        String author = queryParams.get("author");
        String category = queryParams.get("category");

        int page = parsePositiveInt(queryParams.get("page"), 1, "page");
        int size = parsePositiveInt(queryParams.get("size"), 10, "size");
        String sort = queryParams.getOrDefault("sort", "id");
        String order = queryParams.getOrDefault("order", "asc");

        PageResponse<Book> response = bookDAO.search(title, author, category, page, size, sort, order);
        HttpResponseUtil.sendResponse(exchange, 200, response);
    }

    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        Optional<Book> bookOpt = bookDAO.findById(id);
        Book book = bookOpt.orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, book);
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        Book book = JsonUtil.fromJson(requestBody, Book.class);

        validateBook(book);

        // Check for duplicate ISBN
        Optional<Book> existingIsbn = bookDAO.findByIsbn(book.getIsbn());
        if (existingIsbn.isPresent()) {
            throw new DuplicateIsbnException("Book with ISBN '" + book.getIsbn() + "' already exists.");
        }

        if (book.getAvailableQuantity() == null) {
            book.setAvailableQuantity(book.getQuantity());
        }

        Book savedBook = bookDAO.save(book);
        HttpResponseUtil.sendResponse(exchange, 201, savedBook);
    }

    private void handleUpdate(HttpExchange exchange, Long id) throws IOException {
        bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );

        String requestBody = readRequestBody(exchange);
        Book book = JsonUtil.fromJson(requestBody, Book.class);

        validateBook(book);
        book.setId(id);

        Optional<Book> existingIsbn = bookDAO.findByIsbn(book.getIsbn());
        if (existingIsbn.isPresent() && !existingIsbn.get().getId().equals(id)) {
            throw new DuplicateIsbnException("Book with ISBN '" + book.getIsbn() + "' already exists on another record.");
        }

        if (book.getAvailableQuantity() == null) {
            book.setAvailableQuantity(book.getQuantity());
        }

        bookDAO.update(book);
        Book updatedBook = bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, updatedBook);
    }

    private void handleDelete(HttpExchange exchange, Long id) throws IOException {
        bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        bookDAO.deleteById(id);
        HttpResponseUtil.sendNoContent(exchange);
    }

    private void validateBook(Book book) {
        if (book == null) {
            throw new ValidationException("Request payload cannot be null.");
        }

        Map<String, String> errors = new LinkedHashMap<>();

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            errors.put("title", "Book title is required.");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            errors.put("author", "Book author is required.");
        }
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            errors.put("isbn", "Book ISBN is required.");
        }
        if (book.getQuantity() == null || book.getQuantity() <= 0) {
            errors.put("quantity", "Quantity must be a positive integer (> 0).");
        }
        if (book.getAvailableQuantity() != null && book.getAvailableQuantity() < 0) {
            errors.put("availableQuantity", "Available quantity cannot be negative.");
        }
        if (book.getQuantity() != null && book.getAvailableQuantity() != null && book.getAvailableQuantity() > book.getQuantity()) {
            errors.put("availableQuantity", "Available quantity cannot exceed total quantity.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed", errors);
        }
    }

    private int parsePositiveInt(String valStr, int defaultVal, String paramName) {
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

    private Long extractId(String path) {
        String[] segments = path.split("/");
        String idStr = segments[segments.length - 1];
        return Long.parseLong(idStr);
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
