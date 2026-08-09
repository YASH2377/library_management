package com.library.controller;

import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.dto.PageResponse;
import com.library.exception.DuplicateEmailException;
import com.library.exception.InvalidQueryParamException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Member;
import com.library.util.HttpQueryUtil;
import com.library.util.HttpResponseUtil;
import com.library.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * HTTP Controller for Member REST endpoints (/api/members, /api/members/search).
 */
public class MemberController implements HttpHandler {

    private final MemberDAO memberDAO = new MemberDAOImpl();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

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
                    if (path.equals("/api/members/search")) {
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
            System.err.println("Internal Server Error in MemberController: " + e.getMessage());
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

        PageResponse<Member> response = memberDAO.findAll(page, size, sort, order);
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

        PageResponse<Member> response = memberDAO.search(queryStr, page, size, sort, order);
        HttpResponseUtil.sendResponse(exchange, 200, response);
    }

    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        Optional<Member> memberOpt = memberDAO.findById(id);
        Member member = memberOpt.orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, member);
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        Member member = JsonUtil.fromJson(requestBody, Member.class);

        validateMember(member);

        Optional<Member> existingOpt = memberDAO.findByEmail(member.getEmail());
        if (existingOpt.isPresent()) {
            throw new DuplicateEmailException("Email '" + member.getEmail() + "' is already registered to another member.");
        }

        if (member.getMembershipDate() == null) {
            member.setMembershipDate(new Date(System.currentTimeMillis()));
        }

        Member savedMember = memberDAO.save(member);
        HttpResponseUtil.sendResponse(exchange, 201, savedMember);
    }

    private void handleUpdate(HttpExchange exchange, Long id) throws IOException {
        memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );

        String requestBody = readRequestBody(exchange);
        Member member = JsonUtil.fromJson(requestBody, Member.class);

        validateMember(member);
        member.setId(id);

        Optional<Member> existingOpt = memberDAO.findByEmail(member.getEmail());
        if (existingOpt.isPresent() && !existingOpt.get().getId().equals(id)) {
            throw new DuplicateEmailException("Email '" + member.getEmail() + "' is already registered to another member.");
        }

        if (member.getMembershipDate() == null) {
            member.setMembershipDate(new Date(System.currentTimeMillis()));
        }

        memberDAO.update(member);
        Member updatedMember = memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, updatedMember);
    }

    private void handleDelete(HttpExchange exchange, Long id) throws IOException {
        memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
        memberDAO.deleteById(id);
        HttpResponseUtil.sendNoContent(exchange);
    }

    private void validateMember(Member member) {
        if (member == null) {
            throw new ValidationException("Member request payload cannot be null.");
        }

        Map<String, String> errors = new LinkedHashMap<>();

        if (member.getName() == null || member.getName().trim().isEmpty()) {
            errors.put("name", "Member name is required.");
        }
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            errors.put("email", "Member email is required.");
        } else if (!EMAIL_PATTERN.matcher(member.getEmail().trim()).matches()) {
            errors.put("email", "Invalid email format: " + member.getEmail());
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
