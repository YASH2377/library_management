package com.library.model;

import java.sql.Timestamp;

/**
 * Domain model representing a Book entity in the Library System.
 * Corresponds directly to the `books` table in MySQL.
 * 
 * Educational Notes:
 * - POJO (Plain Old Java Object): Encapsulates private fields with public getters/setters.
 * - Constructors: Provides no-arg constructor, creation constructor (without ID), and full constructor.
 * - Timestamp: Uses java.sql.Timestamp to map MySQL TIMESTAMP columns (created_at, updated_at).
 */
public class Book {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private Integer quantity;
    private Integer availableQuantity;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Default No-Arg Constructor (required for frameworks/reflection/flexibility)
    public Book() {}

    // Constructor without ID and timestamps (used when creating a NEW book before database insertion)
    public Book(String title, String author, String isbn, String category, Integer quantity, Integer availableQuantity) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
    }

    // Full Constructor (used when mapping database ResultSet records to Java objects)
    public Book(Long id, String title, String author, String isbn, String category, Integer quantity, Integer availableQuantity, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", category='" + category + '\'' +
                ", quantity=" + quantity +
                ", availableQuantity=" + availableQuantity +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
