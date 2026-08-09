package com.library.dao;

import com.library.config.DatabaseConnection;
import com.library.dto.BorrowHistoryDTO;
import com.library.dto.MostBorrowedBookDTO;
import com.library.dto.ReportSummaryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Implementation of ReportDAO using aggregated SQL queries.
 */
public class ReportDAOImpl implements ReportDAO {

    private static final Logger logger = LoggerFactory.getLogger(ReportDAOImpl.class);

    @Override
    public List<MostBorrowedBookDTO> getMostBorrowedBooks(int limit) {
        int validLimit = limit <= 0 ? 5 : limit;
        String sql = "SELECT b.id AS book_id, b.title, b.author, b.isbn, COUNT(br.id) AS borrow_count " +
                     "FROM books b " +
                     "JOIN borrow_records br ON b.id = br.book_id " +
                     "GROUP BY b.id, b.title, b.author, b.isbn " +
                     "ORDER BY borrow_count DESC " +
                     "LIMIT ?";

        List<MostBorrowedBookDTO> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, validLimit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new MostBorrowedBookDTO(
                            rs.getLong("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("isbn"),
                            rs.getLong("borrow_count")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Error generating most borrowed books report: {}", e.getMessage(), e);
            throw new RuntimeException("Report query failed: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<BorrowHistoryDTO> getCurrentlyBorrowedBooks() {
        String sql = "SELECT br.*, b.title AS book_title, b.isbn AS book_isbn, m.name AS member_name, m.email AS member_email " +
                     "FROM borrow_records br " +
                     "JOIN books b ON br.book_id = b.id " +
                     "JOIN members m ON br.member_id = m.id " +
                     "WHERE br.status = 'ISSUED' " +
                     "ORDER BY br.issue_date DESC";
        return fetchHistoryList(sql, null);
    }

    @Override
    public List<BorrowHistoryDTO> getOverdueBooks(double finePerDay) {
        String sql = "SELECT br.*, b.title AS book_title, b.isbn AS book_isbn, m.name AS member_name, m.email AS member_email, " +
                     "(DATEDIFF(CURRENT_DATE, br.due_date) * ?) AS calculated_fine " +
                     "FROM borrow_records br " +
                     "JOIN books b ON br.book_id = b.id " +
                     "JOIN members m ON br.member_id = m.id " +
                     "WHERE br.status = 'ISSUED' AND br.due_date < CURRENT_DATE " +
                     "ORDER BY br.due_date ASC";
        return fetchHistoryList(sql, finePerDay);
    }

    @Override
    public ReportSummaryDTO getTotalActiveMembers() {
        String sql = "SELECT COUNT(DISTINCT member_id) AS active_count FROM borrow_records WHERE status = 'ISSUED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return new ReportSummaryDTO("totalActiveMembers", rs.getLong("active_count"));
            }
        } catch (SQLException e) {
            logger.error("Error calculating active members count: {}", e.getMessage(), e);
            throw new RuntimeException("Report query failed: " + e.getMessage(), e);
        }
        return new ReportSummaryDTO("totalActiveMembers", 0L);
    }

    private List<BorrowHistoryDTO> fetchHistoryList(String sql, Double finePerDay) {
        List<BorrowHistoryDTO> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (finePerDay != null) {
                stmt.setDouble(1, finePerDay);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    double fine = finePerDay != null ? rs.getDouble("calculated_fine") : rs.getDouble("fine");
                    list.add(new BorrowHistoryDTO(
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
                            fine,
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Error executing report history query: {}", e.getMessage(), e);
            throw new RuntimeException("Report query failed: " + e.getMessage(), e);
        }
        return list;
    }
}
