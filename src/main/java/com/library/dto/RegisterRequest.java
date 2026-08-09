package com.library.dto;

/**
 * Data Transfer Object for user registration requests (POST /api/auth/register).
 */
public class RegisterRequest {
    private String username;
    private String password;
    private String role;     // Optional: ADMIN or MEMBER (defaults to MEMBER)
    private String name;     // Optional: if provided, registers associated Member
    private String email;
    private String phone;

    public RegisterRequest() {}

    public RegisterRequest(String username, String password, String role, String name, String email, String phone) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
