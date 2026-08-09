package com.library.model;

/**
 * Enumeration representing User Roles in the Library Management System.
 * - ADMIN: Full access to managing Books, Members, and Borrow Records.
 * - MEMBER: Access to reading Books, issuing books, and returning books.
 */
public enum Role {
    ADMIN,
    MEMBER;

    public static Role fromString(String roleStr) {
        if (roleStr == null || roleStr.trim().isEmpty()) {
            return MEMBER;
        }
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MEMBER;
        }
    }
}
