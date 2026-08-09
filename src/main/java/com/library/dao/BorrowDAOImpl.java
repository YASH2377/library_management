package com.library.dao;

import com.library.config.DatabaseConnection;
import com.library.model.BorrowRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Implementation of the BorrowDAO interface.
 * Handles database operations for borrow records.
 */
public class BorrowDAOImpl implements BorrowDAO {

    @Override
    public BorrowRecord save(Connection conn, BorrowRecord record) {
        String sql = "INSERT INTO borrow_records (book_id, member_id, issue_date, due_date, status, fine) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, record.getBookId());
            stmt.setLong(2, record.getMemberId());
            stmt.setDate(3, record.getIssueDate());
            stmt.setDate(4, record.getDueDate());
            stmt.setString(5, record.getStatus());
            stmt.setDouble(6, record.getFine() != null ? record.getFine() : 0.0);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        record.setId(generatedKeys.getLong(1));
                    }
                }
            }
            return record;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving borrow record: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Connection conn, BorrowRecord record) {
        String sql = "UPDATE borrow_records SET return_date = ?, status = ?, fine = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, record.getReturnDate());
            stmt.setString(2, record.getStatus());
            stmt.setDouble(3, record.getFine() != null ? record.getFine() : 0.0);
            stmt.setLong(4, record.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating borrow record (ID: " + record.getId() + "): " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<BorrowRecord> findById(Long id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching connection for findById: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<BorrowRecord> findById(Connection conn, Long id) {
        String sql = "SELECT * FROM borrow_records WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBorrowRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding borrow record by ID (" + id + "): " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<BorrowRecord> findAll() {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving all borrow records: " + e.getMessage(), e);
        }
        return records;
    }

    @Override
    public List<com.library.dto.BorrowHistoryDTO> findHistoryByMemberId(Long memberId) {
        String sql = "SELECT br.*, b.title AS book_title, b.isbn AS book_isbn, m.name AS member_name, m.email AS member_email " +
                     "FROM borrow_records br " +
                     "INNER JOIN books b ON br.book_id = b.id " +
                     "INNER JOIN members m ON br.member_id = m.id " +
                     "WHERE br.member_id = ? " +
                     "ORDER BY br.issue_date DESC";
        return executeHistoryQuery(sql, memberId);
    }

    @Override
    public List<com.library.dto.BorrowHistoryDTO> findHistoryByBookId(Long bookId) {
        String sql = "SELECT br.*, b.title AS book_title, b.isbn AS book_isbn, m.name AS member_name, m.email AS member_email " +
                     "FROM borrow_records br " +
                     "INNER JOIN books b ON br.book_id = b.id " +
                     "INNER JOIN members m ON br.member_id = m.id " +
                     "WHERE br.book_id = ? " +
                     "ORDER BY br.issue_date DESC";
        return executeHistoryQuery(sql, bookId);
    }

    private List<com.library.dto.BorrowHistoryDTO> executeHistoryQuery(String sql, Long paramId) {
        List<com.library.dto.BorrowHistoryDTO> historyList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, paramId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    historyList.add(new com.library.dto.BorrowHistoryDTO(
                        rs.getLong("id"),
                        rs.getLong("book_id"),
                        rs.getString("book_title"),
                        rs.getString("book_isbn"),
                        rs.getLong("member_id"),
                        rs.getString("member_name"),
                        rs.getString("member_email"),
                        rs.getDate("issue_date"),
                        rs.getDate("due_date"),
                        rs.getDate("return_date"),
                        rs.getString("status"),
                        rs.getDouble("fine"),
                        rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing borrow history JOIN query: " + e.getMessage(), e);
        }
        return historyList;
    }

    private BorrowRecord mapResultSetToBorrowRecord(ResultSet rs) throws SQLException {
        return new BorrowRecord(
            rs.getLong("id"),
            rs.getLong("book_id"),
            rs.getLong("member_id"),
            rs.getDate("issue_date"),
            rs.getDate("due_date"),
            rs.getDate("return_date"),
            rs.getString("status"),
            rs.getDouble("fine"),
            rs.getTimestamp("created_at")
        );
    }
}
