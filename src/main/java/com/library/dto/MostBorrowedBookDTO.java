package com.library.dto;

/**
 * Data Transfer Object for Most Borrowed Books reporting.
 */
public class MostBorrowedBookDTO {
    private Long bookId;
    private String title;
    private String author;
    private String isbn;
    private long borrowCount;

    public MostBorrowedBookDTO() {}

    public MostBorrowedBookDTO(Long bookId, String title, String author, String isbn, long borrowCount) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.borrowCount = borrowCount;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public long getBorrowCount() {
        return borrowCount;
    }

    public void setBorrowCount(long borrowCount) {
        this.borrowCount = borrowCount;
    }
}
