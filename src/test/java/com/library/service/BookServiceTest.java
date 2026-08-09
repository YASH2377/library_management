package com.library.service;

import com.library.dao.BookDAO;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.exception.ValidationException;
import com.library.model.Book;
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
class BookServiceTest {

    @Mock
    private BookDAO bookDAO;

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookServiceImpl(bookDAO);
    }

    @Test
    void createBook_Success() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884", "Software", 5, 5);
        Book savedBook = new Book(1L, "Clean Code", "Robert C. Martin", "9780132350884", "Software", 5, 5, null, null);

        when(bookDAO.findByIsbn("9780132350884")).thenReturn(Optional.empty());
        when(bookDAO.save(any(Book.class))).thenReturn(savedBook);

        Book result = bookService.createBook(book);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Clean Code", result.getTitle());
        verify(bookDAO).save(book);
    }

    @Test
    void createBook_ValidationError_NullTitle() {
        Book book = new Book("", "Author", "1234567890", "Category", 5, 5);

        ValidationException ex = assertThrows(ValidationException.class, () -> bookService.createBook(book));
        assertTrue(ex.getErrors().containsKey("title"));
        verify(bookDAO, never()).save(any());
    }

    @Test
    void createBook_DuplicateIsbn_ThrowsException() {
        Book book = new Book("Title", "Author", "9780132350884", "Category", 5, 5);
        Book existing = new Book(2L, "Existing", "Author", "9780132350884", "Category", 5, 5, null, null);

        when(bookDAO.findByIsbn("9780132350884")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateIsbnException.class, () -> bookService.createBook(book));
        verify(bookDAO, never()).save(any());
    }

    @Test
    void getBookById_NotFound_ThrowsException() {
        when(bookDAO.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(99L));
    }
}
