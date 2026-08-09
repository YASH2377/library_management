package com.library.dao;

import com.library.config.DatabaseConnection;
import com.library.dto.PageResponse;
import com.library.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * JDBC Implementation of the MemberDAO interface.
 * 
 * Educational Concepts Demonstrated:
 * 1. Date Handling: java.sql.Date is used for mapping SQL DATE columns (`membership_date`).
 * 2. Generated Keys: Generated primary keys (`id`) are retrieved using `stmt.getGeneratedKeys()`.
 * 3. Parameterized Prepared Statements: Protects against SQL injection vulnerabilities.
 * 4. Automatic Resource Cleanup: Uses try-with-resources statement.
 */
public class MemberDAOImpl implements MemberDAO {

    @Override
    public Member save(Member member) {
        String sql = "INSERT INTO members (name, email, phone, membership_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getPhone());
            stmt.setDate(4, member.getMembershipDate());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        member.setId(generatedKeys.getLong(1));
                    }
                }
            }
            return member;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving member record: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Member> findById(Long id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("Error finding member by ID (" + id + "): " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Member> findById(Connection conn, Long id) {
        String sql = "SELECT * FROM members WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToMember(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding member by ID (" + id + ") in transaction: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Member> findByEmail(String email) {
        String sql = "SELECT * FROM members WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToMember(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding member by email (" + email + "): " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    private static final Set<String> ALLOWED_MEMBER_SORT_COLUMNS = Set.of(
        "id", "name", "email", "phone", "membership_date", "created_at"
    );

    @Override
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving all members: " + e.getMessage(), e);
        }
        return members;
    }

    @Override
    public PageResponse<Member> findAll(int page, int size, String sort, String order) {
        return search(null, page, size, sort, order);
    }

    @Override
    public PageResponse<Member> search(String queryStr, int page, int size, String sort, String order) {
        String validSort = ALLOWED_MEMBER_SORT_COLUMNS.contains(sort != null ? sort.toLowerCase() : "") ? sort.toLowerCase() : "id";
        String validOrder = "desc".equalsIgnoreCase(order) ? "DESC" : "ASC";

        StringBuilder whereClause = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (queryStr != null && !queryStr.trim().isEmpty()) {
            whereClause.append(" AND (LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR phone LIKE ?)");
            String term = "%" + queryStr.trim().toLowerCase() + "%";
            params.add(term);
            params.add(term);
            params.add(term);
        }

        String countSql = "SELECT COUNT(*) FROM members" + whereClause;
        long totalElements = 0;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement countStmt = conn.prepareStatement(countSql)) {
            for (int i = 0; i < params.size(); i++) {
                countStmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = countStmt.executeQuery()) {
                if (rs.next()) {
                    totalElements = rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting members for search: " + e.getMessage(), e);
        }

        int offset = (page - 1) * size;
        String dataSql = "SELECT * FROM members" + whereClause + " ORDER BY " + validSort + " " + validOrder + " LIMIT ? OFFSET ?";

        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(dataSql)) {
            int idx = 1;
            for (Object param : params) {
                stmt.setObject(idx++, param);
            }
            stmt.setInt(idx++, size);
            stmt.setInt(idx, offset);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    members.add(mapResultSetToMember(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing paginated member query: " + e.getMessage(), e);
        }

        return new PageResponse<>(members, page, size, totalElements);
    }

    @Override
    public boolean update(Member member) {
        String sql = "UPDATE members SET name = ?, email = ?, phone = ?, membership_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getPhone());
            stmt.setDate(4, member.getMembershipDate());
            stmt.setLong(5, member.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating member (ID: " + member.getId() + "): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM members WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting member (ID: " + id + "): " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to map a single MySQL ResultSet row into a Java Member object.
     */
    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        return new Member(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getDate("membership_date"),
            rs.getTimestamp("created_at"),
            rs.getTimestamp("updated_at")
        );
    }
}
