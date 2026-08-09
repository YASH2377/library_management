package com.library.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.library.dto.UserPrincipal;
import com.library.exception.UnauthorizedException;
import com.library.model.Role;
import com.library.model.User;

import java.util.Date;

/**
 * Utility class for issuing and validating JSON Web Tokens (JWT) using HMAC-SHA256.
 */
public class JwtUtil {

    private static final String SECRET = System.getProperty("jwt.secret", "library-management-system-super-secret-key-2026");
    private static final String ISSUER = "LMS-Auth-Server";
    public static final long EXPIRATION_SECONDS = 86400; // 24 hours

    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET);
    private static final JWTVerifier VERIFIER = JWT.require(ALGORITHM)
            .withIssuer(ISSUER)
            .build();

    public static String generateToken(User user) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + (EXPIRATION_SECONDS * 1000));

        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(user.getUsername())
                .withClaim("userId", user.getId())
                .withClaim("role", user.getRole().name())
                .withClaim("memberId", user.getMemberId())
                .withIssuedAt(now)
                .withExpiresAt(expiresAt)
                .sign(ALGORITHM);
    }

    public static UserPrincipal validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new UnauthorizedException("Missing authentication token.");
        }
        try {
            DecodedJWT jwt = VERIFIER.verify(token.trim());
            Long userId = jwt.getClaim("userId").asLong();
            String username = jwt.getSubject();
            String roleStr = jwt.getClaim("role").asString();
            Long memberId = jwt.getClaim("memberId").isNull() ? null : jwt.getClaim("memberId").asLong();

            Role role = Role.fromString(roleStr);
            return new UserPrincipal(userId, username, role, memberId);
        } catch (JWTVerificationException e) {
            throw new UnauthorizedException("Invalid or expired authentication token: " + e.getMessage());
        }
    }
}
