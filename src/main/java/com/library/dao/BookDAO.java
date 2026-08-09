package com.library.dao;

import com.library.dto.PageResponse;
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
    Optional<Book> findByIsbn(String isbn);
    boolean decrementAvailableQuantity(Connection conn, Long bookId);
    boolean incrementAvailableQuantity(Connection conn, Long bookId);
    List<Book> findAll();
    PageResponse<Book> findAll(int page, int size, String sort, String order);
    PageResponse<Book> search(String title, String author, String category, int page, int size, String sort, String order);
    boolean update(Book book);
    boolean deleteById(Long id);
}
