package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.dto.PageResponse;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.exception.ValidationException;
import com.library.model.Book;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of BookService.
 * Handles business validation, ISBN uniqueness checks, and delegates persistence to BookDAO.
 */
public class BookServiceImpl implements BookService {

    private final BookDAO bookDAO;

    public BookServiceImpl() {
        this.bookDAO = new BookDAOImpl();
    }

    public BookServiceImpl(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    @Override
    public Book createBook(Book book) {
        validateBook(book);
        Optional<Book> existingIsbn = bookDAO.findByIsbn(book.getIsbn());
        if (existingIsbn.isPresent()) {
            throw new DuplicateIsbnException("Book with ISBN '" + book.getIsbn() + "' already exists.");
        }
        if (book.getAvailableQuantity() == null) {
            book.setAvailableQuantity(book.getQuantity());
        }
        return bookDAO.save(book);
    }

    @Override
    public Book getBookById(Long id) {
        return bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
    }

    @Override
    public PageResponse<Book> getAllBooks(int page, int size, String sort, String order) {
        return bookDAO.findAll(page, size, sort, order);
    }

    @Override
    public PageResponse<Book> searchBooks(String title, String author, String category, int page, int size, String sort, String order) {
        return bookDAO.search(title, author, category, page, size, sort, order);
    }

    @Override
    public Book updateBook(Long id, Book book) {
        bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        validateBook(book);
        book.setId(id);

        Optional<Book> existingIsbn = bookDAO.findByIsbn(book.getIsbn());
        if (existingIsbn.isPresent() && !existingIsbn.get().getId().equals(id)) {
            throw new DuplicateIsbnException("Book with ISBN '" + book.getIsbn() + "' already exists on another record.");
        }

        if (book.getAvailableQuantity() == null) {
            book.setAvailableQuantity(book.getQuantity());
        }

        bookDAO.update(book);
        return getBookById(id);
    }

    @Override
    public void deleteBook(Long id) {
        bookDAO.findById(id).orElseThrow(
            () -> new BookNotFoundException("Book not found with ID: " + id)
        );
        bookDAO.deleteById(id);
    }

    private void validateBook(Book book) {
        if (book == null) {
            throw new ValidationException("Request payload cannot be null.");
        }
        Map<String, String> errors = new LinkedHashMap<>();

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            errors.put("title", "Book title is required.");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            errors.put("author", "Book author is required.");
        }
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            errors.put("isbn", "Book ISBN is required.");
        }
        if (book.getQuantity() == null || book.getQuantity() <= 0) {
            errors.put("quantity", "Quantity must be a positive integer (> 0).");
        }
        if (book.getAvailableQuantity() != null && book.getAvailableQuantity() < 0) {
            errors.put("availableQuantity", "Available quantity cannot be negative.");
        }
        if (book.getQuantity() != null && book.getAvailableQuantity() != null && book.getAvailableQuantity() > book.getQuantity()) {
            errors.put("availableQuantity", "Available quantity cannot exceed total quantity.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed", errors);
        }
    }
}
