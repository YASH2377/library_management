package com.library.controller;

import com.library.dto.BorrowRequest;
import com.library.exception.*;
import com.library.model.BorrowRecord;
import com.library.service.BorrowService;
import com.library.service.BorrowServiceImpl;
import com.library.util.HttpResponseUtil;
import com.library.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * HTTP Controller for Borrowing REST endpoints.
 * Implements HttpHandler to receive requests from JDK HttpServer.
 *
 * Endpoints:
 * POST /api/borrow
 * GET  /api/borrow
 * GET  /api/borrow/{id}
 * PUT  /api/borrow/{id}/return
 */
public class BorrowController implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(BorrowController.class);
    private final BorrowService borrowService;

    public BorrowController() {
        this.borrowService = new BorrowServiceImpl();
    }

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            // Remove trailing slash for uniform matching
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            switch (method) {
                case "POST":
                    if (path.equals("/api/borrow")) {
                        handleIssue(exchange);
                    } else {
                        HttpResponseUtil.sendError(exchange, 404, "Endpoint Not Found");
                    }
                    break;

                case "GET":
                    if (path.equals("/api/borrow")) {
                        handleGetAll(exchange);
                    } else {
                        Long id = extractId(path);
                        handleGetById(exchange, id);
                    }
                    break;

                case "PUT":
                    if (path.endsWith("/return")) {
                        Long id = extractReturnId(path);
                        handleReturn(exchange, id);
                    } else {
                        HttpResponseUtil.sendError(exchange, 404, "Endpoint Not Found");
                    }
                    break;

                default:
                    HttpResponseUtil.sendError(exchange, 405, "Method Not Allowed: " + method);
            }
        } catch (BookNotFoundException | MemberNotFoundException | BorrowRecordNotFoundException e) {
            HttpResponseUtil.sendError(exchange, 404, e.getMessage());
        } catch (BookUnavailableException | AlreadyReturnedException | ValidationException e) {
            HttpResponseUtil.sendError(exchange, 400, e.getMessage());
        } catch (NumberFormatException e) {
            HttpResponseUtil.sendError(exchange, 400, "Invalid ID format in request URL.");
        } catch (Exception e) {
            logger.error("Internal Server Error in BorrowController: {}", e.getMessage(), e);
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void handleIssue(HttpExchange exchange) throws IOException {
        String bodyStr = readRequestBody(exchange);
        BorrowRequest request = JsonUtil.fromJson(bodyStr, BorrowRequest.class);
        BorrowRecord record = borrowService.issueBook(request.getBookId(), request.getMemberId(), request.getRentalDays());
        HttpResponseUtil.sendResponse(exchange, 201, record);
    }

    private void handleGetAll(HttpExchange exchange) throws IOException {
        List<BorrowRecord> records = borrowService.getAllBorrowRecords();
        HttpResponseUtil.sendResponse(exchange, 200, records);
    }

    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        BorrowRecord record = borrowService.getBorrowRecordById(id);
        HttpResponseUtil.sendResponse(exchange, 200, record);
    }

    private void handleReturn(HttpExchange exchange, Long id) throws IOException {
        BorrowRecord record = borrowService.returnBook(id);
        HttpResponseUtil.sendResponse(exchange, 200, record);
    }

    private Long extractId(String path) {
        String[] segments = path.split("/");
        return Long.parseLong(segments[segments.length - 1]);
    }

    private Long extractReturnId(String path) {
        // Path format: /api/borrow/{id}/return -> segments = ["", "api", "borrow", "{id}", "return"]
        String[] segments = path.split("/");
        return Long.parseLong(segments[segments.length - 2]);
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
