package com.library.dao;

import com.library.model.Book;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) Interface for Book entities.
 * Defines standard CRUD (Create, Read, Update, Delete) contracts.
 */
public interface BookDAO {
    Book save(Book book);
    Optional<Book> findById(Long id);
    List<Book> findAll();
    boolean update(Book book);
    boolean deleteById(Long id);
}
