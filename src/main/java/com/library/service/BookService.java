package com.library.service;

import com.library.dto.PageResponse;
import com.library.model.Book;

/**
 * Service Layer Interface for Book business operations.
 * Defines domain business contracts and validation boundaries for Books.
 */
public interface BookService {
    Book createBook(Book book);
    Book getBookById(Long id);
    PageResponse<Book> getAllBooks(int page, int size, String sort, String order);
    PageResponse<Book> searchBooks(String title, String author, String category, int page, int size, String sort, String order);
    Book updateBook(Long id, Book book);
    void deleteBook(Long id);
}
