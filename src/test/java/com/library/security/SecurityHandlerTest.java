package com.library.security;

import com.library.model.Role;
import com.library.model.User;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SecurityHandlerTest {

    private boolean targetHandlerInvoked;
    private SecurityHandler securityHandler;
    private FakeHttpExchange exchange;

    @BeforeEach
    void setUp() {
        targetHandlerInvoked = false;
        securityHandler = new SecurityHandler(ex -> targetHandlerInvoked = true);
        exchange = new FakeHttpExchange();
    }

    @Test
    void handle_PublicEndpoint_BypassesAuth() throws Exception {
        exchange.setUri(new URI("/api/auth/login"));
        exchange.setMethod("POST");

        securityHandler.handle(exchange);

        assertTrue(targetHandlerInvoked);
        assertEquals(0, exchange.getResponseCode());
    }

    @Test
    void handle_MissingToken_Returns401() throws Exception {
        exchange.setUri(new URI("/api/books"));
        exchange.setMethod("GET");

        securityHandler.handle(exchange);

        assertFalse(targetHandlerInvoked);
        assertEquals(401, exchange.getResponseCode());
    }

    @Test
    void handle_InvalidToken_Returns401() throws Exception {
        exchange.setUri(new URI("/api/books"));
        exchange.setMethod("GET");
        exchange.getRequestHeaders().add("Authorization", "Bearer invalid-token");

        securityHandler.handle(exchange);

        assertFalse(targetHandlerInvoked);
        assertEquals(401, exchange.getResponseCode());
    }

    @Test
    void handle_UnauthorizedRole_MemberDeletingBook_Returns403() throws Exception {
        User memberUser = new User(2L, "member", "hash", Role.MEMBER, 1L, null);
        String token = JwtUtil.generateToken(memberUser);

        exchange.setUri(new URI("/api/books/1"));
        exchange.setMethod("DELETE");
        exchange.getRequestHeaders().add("Authorization", "Bearer " + token);

        securityHandler.handle(exchange);

        assertFalse(targetHandlerInvoked);
        assertEquals(403, exchange.getResponseCode());
    }

    @Test
    void handle_AuthorizedRole_AdminDeletingBook_Success() throws Exception {
        User adminUser = new User(1L, "admin", "hash", Role.ADMIN, null, null);
        String token = JwtUtil.generateToken(adminUser);

        exchange.setUri(new URI("/api/books/1"));
        exchange.setMethod("DELETE");
        exchange.getRequestHeaders().add("Authorization", "Bearer " + token);

        securityHandler.handle(exchange);

        assertTrue(targetHandlerInvoked);
        assertEquals(0, exchange.getResponseCode()); // 0 means sendResponseHeaders was not called by SecurityHandler
    }

    private static class FakeHttpExchange extends HttpExchange {
        private final Headers requestHeaders = new Headers();
        private final Headers responseHeaders = new Headers();
        private final Map<String, Object> attributes = new HashMap<>();
        private URI uri;
        private String method;
        private int responseCode = 0;
        private final ByteArrayOutputStream responseBody = new ByteArrayOutputStream();
        private final ByteArrayInputStream requestBody = new ByteArrayInputStream(new byte[0]);

        public void setUri(URI uri) {
            this.uri = uri;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public int getResponseCode() {
            return responseCode;
        }

        @Override
        public Headers getRequestHeaders() {
            return requestHeaders;
        }

        @Override
        public Headers getResponseHeaders() {
            return responseHeaders;
        }

        @Override
        public URI getRequestURI() {
            return uri;
        }

        @Override
        public String getRequestMethod() {
            return method;
        }

        @Override
        public HttpContext getHttpContext() {
            return null;
        }

        @Override
        public void close() {}

        @Override
        public InputStream getRequestBody() {
            return requestBody;
        }

        @Override
        public OutputStream getResponseBody() {
            return responseBody;
        }

        @Override
        public void sendResponseHeaders(int rCode, long responseLength) {
            this.responseCode = rCode;
        }

        @Override
        public InetSocketAddress getRemoteAddress() {
            return null;
        }

        @Override
        public InetSocketAddress getLocalAddress() {
            return null;
        }

        @Override
        public String getProtocol() {
            return "HTTP/1.1";
        }

        @Override
        public Object getAttribute(String name) {
            return attributes.get(name);
        }

        @Override
        public void setAttribute(String name, Object value) {
            attributes.put(name, value);
        }

        @Override
        public void setStreams(InputStream i, OutputStream o) {}

        @Override
        public HttpPrincipal getPrincipal() {
            return null;
        }
    }
}
