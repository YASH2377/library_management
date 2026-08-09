package com.library.dao;

import com.library.model.User;

import java.util.Optional;

/**
 * Data Access Object Interface for User entity operations.
 */
public interface UserDAO {
    User save(User user);
    Optional<User> findByUsername(String username);
    Optional<User> findById(Long id);
}
