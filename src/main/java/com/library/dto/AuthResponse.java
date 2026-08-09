package com.library.dto;

import com.library.model.Role;

/**
 * Data Transfer Object returned upon successful authentication.
 * Contains JWT token, username, role, and expiration bounds.
 */
public class AuthResponse {
    private String token;
    private String username;
    private Role role;
    private long expiresInSeconds;

    public AuthResponse() {}

    public AuthResponse(String token, String username, Role role, long expiresInSeconds) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.expiresInSeconds = expiresInSeconds;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public void setExpiresInSeconds(long expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
    }
}
