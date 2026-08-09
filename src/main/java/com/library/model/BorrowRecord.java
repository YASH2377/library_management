package com.library.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Domain model representing a BorrowRecord entity in the Library System.
 * Corresponds directly to the `borrow_records` table in MySQL.
 */
public class BorrowRecord {
    private Long id;
    private Long bookId;
    private Long memberId;
    private Date issueDate;
    private Date dueDate;
    private Date returnDate;
    private String status; // "ISSUED", "RETURNED"
    private Double fine;
    private Timestamp createdAt;

    // Default No-Arg Constructor
    public BorrowRecord() {}

    // Creation Constructor (used when issuing a book)
    public BorrowRecord(Long bookId, Long memberId, Date issueDate, Date dueDate, String status, Double fine) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.status = status;
        this.fine = fine;
    }

    // Full Constructor (used when fetching from Database)
    public BorrowRecord(Long id, Long bookId, Long memberId, Date issueDate, Date dueDate, Date returnDate, String status, Double fine, Timestamp createdAt) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.fine = fine;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public Date getIssueDate() { return issueDate; }
    public void setIssueDate(Date issueDate) { this.issueDate = issueDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getFine() { return fine; }
    public void setFine(Double fine) { this.fine = fine; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "BorrowRecord{" +
                "id=" + id +
                ", bookId=" + bookId +
                ", memberId=" + memberId +
                ", issueDate=" + issueDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", status='" + status + '\'' +
                ", fine=" + fine +
                ", createdAt=" + createdAt +
                '}';
    }
}
