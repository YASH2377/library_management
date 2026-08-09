package com.library.service;

import com.library.dao.MemberDAO;
import com.library.dao.UserDAO;
import com.library.dto.AuthResponse;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.exception.UnauthorizedException;
import com.library.exception.ValidationException;
import com.library.model.Role;
import com.library.model.User;
import com.library.security.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private MemberDAO memberDAO;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userDAO, memberDAO);
    }

    @Test
    void login_Successful() {
        String rawPassword = "password123";
        String hash = PasswordUtil.hashPassword(rawPassword);
        User user = new User(1L, "john", hash, Role.MEMBER, 10L, null);

        when(userDAO.findByUsername("john")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("john", rawPassword));

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals("john", response.getUsername());
        assertEquals(Role.MEMBER, response.getRole());
    }

    @Test
    void login_WrongPassword_ThrowsUnauthorizedException() {
        String hash = PasswordUtil.hashPassword("correctPassword");
        User user = new User(1L, "john", hash, Role.MEMBER, 10L, null);

        when(userDAO.findByUsername("john")).thenReturn(Optional.of(user));

        UnauthorizedException ex = assertThrows(UnauthorizedException.class, () ->
                authService.login(new LoginRequest("john", "wrongPassword"))
        );
        assertEquals("Invalid username or password.", ex.getMessage());
    }

    @Test
    void login_UnknownUser_ThrowsUnauthorizedException() {
        when(userDAO.findByUsername("unknown")).thenReturn(Optional.empty());

        UnauthorizedException ex = assertThrows(UnauthorizedException.class, () ->
                authService.login(new LoginRequest("unknown", "anyPassword"))
        );
        assertEquals("Invalid username or password.", ex.getMessage());
    }

    @Test
    void register_Successful() {
        RegisterRequest request = new RegisterRequest("newuser", "securePass123", "ADMIN", null, null, null);

        when(userDAO.findByUsername("newuser")).thenReturn(Optional.empty());
        when(userDAO.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(5L);
            return u;
        });

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals("newuser", response.getUsername());
        assertEquals(Role.ADMIN, response.getRole());
        verify(userDAO).save(any(User.class));
    }

    @Test
    void register_DuplicateUsername_ThrowsValidationException() {
        RegisterRequest request = new RegisterRequest("john", "securePass123", "MEMBER", null, null, null);
        User existing = new User(1L, "john", "hash", Role.MEMBER, null, null);

        when(userDAO.findByUsername("john")).thenReturn(Optional.of(existing));

        assertThrows(ValidationException.class, () -> authService.register(request));
        verify(userDAO, never()).save(any());
    }
}
