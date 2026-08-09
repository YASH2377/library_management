package com.library.service;

import com.library.config.DatabaseConnection;
import com.library.dao.*;
import com.library.exception.*;
import com.library.model.Book;
import com.library.model.BorrowRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Implementation of BorrowService.
 * Contains business logic and JDBC transaction management (commit & rollback).
 */
public class BorrowServiceImpl implements BorrowService {

    private final BorrowDAO borrowDAO;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private static final double FINE_PER_DAY = 2.00; // $2.00 per day late fine

    public BorrowServiceImpl() {
        this.borrowDAO = new BorrowDAOImpl();
        this.bookDAO = new BookDAOImpl();
        this.memberDAO = new MemberDAOImpl();
    }

    public BorrowServiceImpl(BorrowDAO borrowDAO, BookDAO bookDAO, MemberDAO memberDAO) {
        this.borrowDAO = borrowDAO;
        this.bookDAO = bookDAO;
        this.memberDAO = memberDAO;
    }

    @Override
    public BorrowRecord issueBook(Long bookId, Long memberId, Integer rentalDays) {
        if (bookId == null || memberId == null) {
            throw new ValidationException("Book ID and Member ID are required.");
        }
        int days = (rentalDays != null && rentalDays > 0) ? rentalDays : 14;

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            // Start Transaction Boundary
            conn.setAutoCommit(false);

            // 1. Verify Book Exists
            Book book = bookDAO.findById(conn, bookId).orElseThrow(
                () -> new BookNotFoundException("Book not found with ID: " + bookId)
            );

            // 2. Verify Member Exists
            memberDAO.findById(conn, memberId).orElseThrow(
                () -> new MemberNotFoundException("Member not found with ID: " + memberId)
            );

            // 3. Verify available_quantity > 0
            if (book.getAvailableQuantity() <= 0) {
                throw new BookUnavailableException("Book '" + book.getTitle() + "' is currently out of stock (available: 0).");
            }

            // 4. Set issue date & calculate due date
            LocalDate today = LocalDate.now();
            LocalDate due = today.plusDays(days);

            BorrowRecord record = new BorrowRecord(
                bookId,
                memberId,
                Date.valueOf(today),
                Date.valueOf(due),
                "ISSUED",
                0.0
            );

            // 5. Save borrow record
            BorrowRecord savedRecord = borrowDAO.save(conn, record);

            // 6. Decrease available quantity
            boolean updated = bookDAO.decrementAvailableQuantity(conn, bookId);
            if (!updated) {
                throw new BookUnavailableException("Failed to update available quantity for book ID: " + bookId);
            }

            // Commit Transaction: Both operations succeed together
            conn.commit();
            return savedRecord;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    // Rollback Transaction: Revert all changes if any error occurs
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Failed to rollback transaction: " + ex.getMessage());
                }
            }
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Error processing book issue transaction: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Failed to reset autoCommit/close connection: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public BorrowRecord returnBook(Long borrowId) {
        if (borrowId == null) {
            throw new ValidationException("Borrow Record ID is required.");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Verify borrow record exists
            BorrowRecord record = borrowDAO.findById(conn, borrowId).orElseThrow(
                () -> new BorrowRecordNotFoundException("Borrow record not found with ID: " + borrowId)
            );

            // 2. Prevent duplicate return
            if ("RETURNED".equalsIgnoreCase(record.getStatus())) {
                throw new AlreadyReturnedException("Borrow record (ID: " + borrowId + ") has already been returned.");
            }

            // 3. Set return date
            LocalDate today = LocalDate.now();
            record.setReturnDate(Date.valueOf(today));
            record.setStatus("RETURNED");

            // 4. Calculate late fine
            LocalDate dueDate = record.getDueDate().toLocalDate();
            long overdueDays = ChronoUnit.DAYS.between(dueDate, today);
            if (overdueDays > 0) {
                record.setFine(overdueDays * FINE_PER_DAY);
            } else {
                record.setFine(0.0);
            }

            // 5. Update borrow record
            borrowDAO.update(conn, record);

            // 6. Increase available quantity
            bookDAO.incrementAvailableQuantity(conn, record.getBookId());

            // Commit Transaction
            conn.commit();
            return record;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Failed to rollback transaction: " + ex.getMessage());
                }
            }
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Error processing book return transaction: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Failed to reset autoCommit/close connection: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public BorrowRecord getBorrowRecordById(Long id) {
        return borrowDAO.findById(id).orElseThrow(
            () -> new BorrowRecordNotFoundException("Borrow record not found with ID: " + id)
        );
    }

    @Override
    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowDAO.findAll();
    }

    @Override
    public List<com.library.dto.BorrowHistoryDTO> getMemberBorrowHistory(Long memberId) {
        memberDAO.findById(memberId).orElseThrow(
            () -> new com.library.exception.MemberNotFoundException("Member not found with ID: " + memberId)
        );
        return borrowDAO.findHistoryByMemberId(memberId);
    }

    @Override
    public List<com.library.dto.BorrowHistoryDTO> getBookBorrowHistory(Long bookId) {
        bookDAO.findById(bookId).orElseThrow(
            () -> new com.library.exception.BookNotFoundException("Book not found with ID: " + bookId)
        );
        return borrowDAO.findHistoryByBookId(bookId);
    }
}
