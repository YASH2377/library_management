package com.library.dto;

import com.library.model.Role;

/**
 * Represents the authenticated user principal context attached to HttpExchange attributes.
 */
public class UserPrincipal {
    private final Long userId;
    private final String username;
    private final Role role;
    private final Long memberId;

    public UserPrincipal(Long userId, String username, Role role, Long memberId) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.memberId = memberId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public Long getMemberId() {
        return memberId;
    }
}
