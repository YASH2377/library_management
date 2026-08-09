package com.library.controller;

import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.exception.DuplicateEmailException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Member;
import com.library.util.HttpResponseUtil;
import com.library.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

/**
 * HTTP Controller for Member REST endpoints (/api/members).
 * Implements HttpHandler to process requests from the JDK HttpServer.
 *
 * Educational Notes:
 * - Follows the same architectural structure as BookController.
 * - Handles validation (required fields, email format) and email uniqueness checks.
 * - Translates business exceptions into clean HTTP status codes (200, 201, 204, 400, 404, 409, 500).
 */
public class MemberController implements HttpHandler {

    private final MemberDAO memberDAO = new MemberDAOImpl();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();      // GET, POST, PUT, DELETE
            String path = exchange.getRequestURI().getPath();  // /api/members or /api/members/1

            // Remove trailing slash for uniform matching
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            switch (method) {
                case "GET":
                    if (path.equals("/api/members")) {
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
            HttpResponseUtil.sendError(exchange, 400, e.getMessage());
        } catch (NumberFormatException e) {
            HttpResponseUtil.sendError(exchange, 400, "Invalid member ID format. ID must be a number.");
        } catch (Exception e) {
            System.err.println("Internal Server Error in MemberController: " + e.getMessage());
            e.printStackTrace();
            HttpResponseUtil.sendError(exchange, 500, "Internal Server Error");
        }
    }

    /**
     * GET /api/members — Retrieve all members from the database.
     */
    private void handleGetAll(HttpExchange exchange) throws IOException {
        List<Member> members = memberDAO.findAll();
        HttpResponseUtil.sendResponse(exchange, 200, members);
    }

    /**
     * GET /api/members/{id} — Retrieve a single member by ID.
     */
    private void handleGetById(HttpExchange exchange, Long id) throws IOException {
        Optional<Member> memberOpt = memberDAO.findById(id);
        Member member = memberOpt.orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
        HttpResponseUtil.sendResponse(exchange, 200, member);
    }

    /**
     * POST /api/members — Create a new member.
     * Validates input payload and checks for duplicate email addresses.
     */
    private void handleCreate(HttpExchange exchange) throws IOException {
        String requestBody = readRequestBody(exchange);
        Member member = JsonUtil.fromJson(requestBody, Member.class);

        validateMember(member);

        // Check for duplicate email
        Optional<Member> existingOpt = memberDAO.findByEmail(member.getEmail());
        if (existingOpt.isPresent()) {
            throw new DuplicateEmailException("Email '" + member.getEmail() + "' is already registered to another member.");
        }

        // Set default membership date if missing
        if (member.getMembershipDate() == null) {
            member.setMembershipDate(new Date(System.currentTimeMillis()));
        }

        Member savedMember = memberDAO.save(member);
        HttpResponseUtil.sendResponse(exchange, 201, savedMember);
    }

    /**
     * PUT /api/members/{id} — Update an existing member by ID.
     * Ensures email uniqueness across other members.
     */
    private void handleUpdate(HttpExchange exchange, Long id) throws IOException {
        // Verify member exists
        memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );

        String requestBody = readRequestBody(exchange);
        Member member = JsonUtil.fromJson(requestBody, Member.class);

        validateMember(member);
        member.setId(id);

        // Check if email is already taken by a DIFFERENT member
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

    /**
     * DELETE /api/members/{id} — Delete a member by ID.
     */
    private void handleDelete(HttpExchange exchange, Long id) throws IOException {
        memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
        memberDAO.deleteById(id);
        HttpResponseUtil.sendNoContent(exchange);
    }

    /**
     * Basic validation rules for member entities.
     */
    private void validateMember(Member member) {
        if (member == null) {
            throw new ValidationException("Member request payload cannot be null.");
        }
        if (member.getName() == null || member.getName().trim().isEmpty()) {
            throw new ValidationException("Member name is required.");
        }
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            throw new ValidationException("Member email is required.");
        }
        if (!member.getEmail().contains("@") || !member.getEmail().contains(".")) {
            throw new ValidationException("Invalid email format: " + member.getEmail());
        }
    }

    /**
     * Extracts numeric ID from the request path.
     */
    private Long extractId(String path) {
        String[] segments = path.split("/");
        String idStr = segments[segments.length - 1];
        return Long.parseLong(idStr);
    }

    /**
     * Reads the UTF-8 input stream from HttpExchange.
     */
    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
