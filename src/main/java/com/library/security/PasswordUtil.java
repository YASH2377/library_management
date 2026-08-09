package com.library.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Security Utility for hashing raw passwords and verifying hashes using BCrypt.
 * Cost factor is set to 12 (4096 rounds) to prevent brute-force attacks.
 */
public class PasswordUtil {

    private static final int BCRYPT_COST = 12;

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, rawPassword.toCharArray());
    }

    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        BCrypt.Result result = BCrypt.verifyer().verify(rawPassword.toCharArray(), storedHash);
        return result.verified;
    }
}
