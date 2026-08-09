package com.library.controller;

import com.library.dto.BorrowHistoryDTO;
import com.library.dto.MostBorrowedBookDTO;
import com.library.dto.ReportSummaryDTO;
import com.library.service.ReportService;
import com.library.service.ReportServiceImpl;
import com.library.util.HttpQueryUtil;
import com.library.util.HttpResponseUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * HTTP Controller for Library Analytics & Reporting endpoints (/api/reports/*).
 * Protected under ADMIN role authorization.
 */
public class ReportController implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);
    private final ReportService reportService;

    public ReportController() {
        this.reportService = new ReportServiceImpl();
    }

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            if ("GET".equalsIgnoreCase(method)) {
                if (path.equals("/api/reports/most-borrowed-books")) {
                    handleMostBorrowedBooks(exchange);
                    return;
                } else if (path.equals("/api/reports/currently-borrowed-books")) {
                    handleCurrentlyBorrowedBooks(exchange);
                    return;
                } else if (path.equals("/api/reports/overdue-books")) {
                    handleOverdueBooks(exchange);
                    return;
                } else if (path.equals("/api/reports/total-active-members")) {
                    handleTotalActiveMembers(exchange);
                    return;
                }
            }

            HttpResponseUtil.sendError(exchange, 405, "Method Not Allowed: " + method + " for path " + path);
        } catch (Exception e) {
            logger.error("Internal Server Error in ReportController: {}", e.getMessage(), e);
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void handleMostBorrowedBooks(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = HttpQueryUtil.parseQueryParams(exchange.getRequestURI());
        int limit = 5;
        if (queryParams.containsKey("limit")) {
            try {
                limit = Integer.parseInt(queryParams.get("limit"));
            } catch (NumberFormatException ignored) {}
        }
        List<MostBorrowedBookDTO> report = reportService.getMostBorrowedBooks(limit);
        HttpResponseUtil.sendResponse(exchange, 200, report);
    }

    private void handleCurrentlyBorrowedBooks(HttpExchange exchange) throws IOException {
        List<BorrowHistoryDTO> report = reportService.getCurrentlyBorrowedBooks();
        HttpResponseUtil.sendResponse(exchange, 200, report);
    }

    private void handleOverdueBooks(HttpExchange exchange) throws IOException {
        List<BorrowHistoryDTO> report = reportService.getOverdueBooks();
        HttpResponseUtil.sendResponse(exchange, 200, report);
    }

    private void handleTotalActiveMembers(HttpExchange exchange) throws IOException {
        ReportSummaryDTO summary = reportService.getTotalActiveMembers();
        HttpResponseUtil.sendResponse(exchange, 200, summary);
    }
}
