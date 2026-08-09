package com.library.dao;

import com.library.model.Book;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) Interface for Book entities.
 * Defines standard CRUD (Create, Read, Update, Delete) contracts.
 */
public interface BookDAO {
    Book save(Book book);
    Optional<Book> findById(Long id);
    Optional<Book> findById(Connection conn, Long id);
    boolean decrementAvailableQuantity(Connection conn, Long bookId);
    boolean incrementAvailableQuantity(Connection conn, Long bookId);
    List<Book> findAll();
    boolean update(Book book);
    boolean deleteById(Long id);
}
