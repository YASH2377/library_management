package com.library.service;

import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.dao.UserDAO;
import com.library.dao.UserDAOImpl;
import com.library.dto.AuthResponse;
import com.library.dto.LoginRequest;
import com.library.dto.RegisterRequest;
import com.library.exception.UnauthorizedException;
import com.library.exception.ValidationException;
import com.library.model.Member;
import com.library.model.Role;
import com.library.model.User;
import com.library.security.JwtUtil;
import com.library.security.PasswordUtil;

import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of AuthService.
 * Encapsulates user registration, BCrypt password hashing, authentication, and JWT token issuance.
 */
public class AuthServiceImpl implements AuthService {

    private final UserDAO userDAO;
    private final MemberDAO memberDAO;

    public AuthServiceImpl() {
        this.userDAO = new UserDAOImpl();
        this.memberDAO = new MemberDAOImpl();
    }

    public AuthServiceImpl(UserDAO userDAO, MemberDAO memberDAO) {
        this.userDAO = userDAO;
        this.memberDAO = memberDAO;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (request == null) {
            throw new ValidationException("Registration payload cannot be null.");
        }

        Map<String, String> errors = new LinkedHashMap<>();
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            errors.put("username", "Username is required.");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            errors.put("password", "Password is required.");
        } else if (request.getPassword().trim().length() < 6) {
            errors.put("password", "Password must be at least 6 characters long.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed", errors);
        }

        String username = request.getUsername().trim().toLowerCase();
        Optional<User> existingUser = userDAO.findByUsername(username);
        if (existingUser.isPresent()) {
            errors.put("username", "Username '" + username + "' is already taken.");
            throw new ValidationException("Registration failed", errors);
        }

        Long memberId = null;
        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            Optional<Member> memberOpt = memberDAO.findByEmail(request.getEmail().trim());
            if (memberOpt.isPresent()) {
                memberId = memberOpt.get().getId();
            } else if (request.getName() != null && !request.getName().trim().isEmpty()) {
                Member newMember = new Member(
                        request.getName().trim(),
                        request.getEmail().trim(),
                        request.getPhone(),
                        new Date(System.currentTimeMillis())
                );
                Member savedMember = memberDAO.save(newMember);
                memberId = savedMember.getId();
            }
        }

        Role role = Role.fromString(request.getRole());
        String passwordHash = PasswordUtil.hashPassword(request.getPassword().trim());

        User user = new User(username, passwordHash, role, memberId);
        User savedUser = userDAO.save(user);

        com.library.util.AuditLogger.audit(username, "USER_REGISTER", "Registered role=" + role + ", memberId=" + memberId, null);

        String token = JwtUtil.generateToken(savedUser);
        return new AuthResponse(token, savedUser.getUsername(), savedUser.getRole(), JwtUtil.EXPIRATION_SECONDS);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            throw new UnauthorizedException("Username and password are required.");
        }

        String username = request.getUsername().trim().toLowerCase();
        User user = userDAO.findByUsername(username).orElseThrow(() -> {
            com.library.util.AuditLogger.audit(username, "USER_LOGIN_FAILED", "Unknown username", null);
            return new UnauthorizedException("Invalid username or password.");
        });

        boolean validPassword = PasswordUtil.verifyPassword(request.getPassword(), user.getPasswordHash());
        if (!validPassword) {
            com.library.util.AuditLogger.audit(username, "USER_LOGIN_FAILED", "Invalid password", null);
            throw new UnauthorizedException("Invalid username or password.");
        }

        com.library.util.AuditLogger.audit(username, "USER_LOGIN_SUCCESS", "Role=" + user.getRole(), null);

        String token = JwtUtil.generateToken(user);
        return new AuthResponse(token, user.getUsername(), user.getRole(), JwtUtil.EXPIRATION_SECONDS);
    }
}
