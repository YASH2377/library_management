package com.library.controller;

import com.library.dto.PageResponse;
import com.library.exception.DuplicateEmailException;
import com.library.exception.InvalidQueryParamException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Member;
import com.library.service.MemberService;
import com.library.service.MemberServiceImpl;
import com.library.util.HttpQueryUtil;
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
import java.util.Map;

/**
 * HTTP Controller for Member REST endpoints (/api/members, /api/members/search).
 * Delegates business logic to MemberService.
 */
public class MemberController implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(MemberController.class);
    private final MemberService memberService;
    private final com.library.service.BorrowService borrowService;

    public MemberController() {
        this.memberService = new MemberServiceImpl();
        this.borrowService = new com.library.service.BorrowServiceImpl();
    }

    public MemberController(MemberService memberService, com.library.service.BorrowService borrowService) {
        this.memberService = memberService;
        this.borrowService = borrowService;
    }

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
                    if (path.endsWith("/borrow-history")) {
                        Long id = extractIdFromHistoryPath(path, "/borrow-history");
                        handleBorrowHistory(exchange, id);
                    } else if (path.equals("/api/members/search")) {
                        handleSearch(exchange);
                    } else if (path.equals("/api/members")) {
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
        } catch (MemberNotFoundException e) {
            HttpResponseUtil.sendError(exchange, 404, e.getMessage());
        } catch (DuplicateEmailException e) {
            HttpResponseUtil.sendError(exchange, 409, e.getMessage());
        } catch (ValidationException e) {
            HttpResponseUtil.sendError(exchange, 400, e.getMessage(), e.getErrors());
        } catch (InvalidQueryParamException | NumberFormatException e) {
            HttpResponseUtil.sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            logger.error("Internal Server Error in MemberController: {}", e.getMessage(), e);
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void handleGetAll(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = HttpQueryUtil.parseQueryParams(exchange.getRequestURI());
        int page = parsePositiveInt(queryParams.get("page"), 1, "page");
        int size = parsePositiveInt(queryParams.get("size"), 10, "size");
        String sort = queryParams.getOrDefault("sort", "id");
        String order = queryParams.getOrDefault("order", "asc");

        PageResponse<Member> response = memberService.getAllMembers(page, size, sort, order);
        HttpResponseUtil.sendResponse(exchange, 200, response);
    }

    private void handleSearch(HttpExchange exchange) throws IOException {
        Map<String, String> queryParams = HttpQueryUtil.parseQueryParams(exchange.getRequestURI());
        String queryStr = queryParams.get("query");
        if (queryStr == null) {
            queryStr = queryParams.get("name");
        }
        if (queryStr == null) {
            queryStr = queryParams.get("email");
        }

        int page = parsePositiveInt(queryParams.get("page"), 1, "page");
        int size = parsePositiveInt(queryParams.get("size"), 10, "size");
        String sort = queryParams.getOrDefault("sort", "id");
        String order = queryParams.getOrDefault("order", "asc");

        PageResponse<Member> response = memberService.searchMembers(queryStr, page, size, sort, order);
        HttpResponseUtil.sendResponse(exchange, 200, response);
    }

    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        Member member = memberService.getMemberById(id);
        HttpResponseUtil.sendResponse(exchange, 200, member);
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        Member member = JsonUtil.fromJson(requestBody, Member.class);
        Member savedMember = memberService.createMember(member);
        HttpResponseUtil.sendResponse(exchange, 201, savedMember);
    }

    private void handleUpdate(HttpExchange exchange, Long id) throws IOException {
        String requestBody = readRequestBody(exchange);
        Member member = JsonUtil.fromJson(requestBody, Member.class);
        Member updatedMember = memberService.updateMember(id, member);
        HttpResponseUtil.sendResponse(exchange, 200, updatedMember);
    }

    private void handleDelete(HttpExchange exchange, Long id) throws IOException {
        memberService.deleteMember(id);
        HttpResponseUtil.sendNoContent(exchange);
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

    private void handleBorrowHistory(HttpExchange exchange, Long id) throws IOException {
        List<com.library.dto.BorrowHistoryDTO> history = borrowService.getMemberBorrowHistory(id);
        HttpResponseUtil.sendResponse(exchange, 200, history);
    }

    private Long extractIdFromHistoryPath(String path, String suffix) {
        String base = path.substring(0, path.length() - suffix.length());
        String[] segments = base.split("/");
        return Long.parseLong(segments[segments.length - 1]);
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
