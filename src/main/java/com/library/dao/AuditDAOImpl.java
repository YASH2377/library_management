package com.library.dao;

import com.library.config.DatabaseConnection;
import com.library.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Implementation of AuditDAO interface.
 */
public class AuditDAOImpl implements AuditDAO {

    private static final Logger logger = LoggerFactory.getLogger(AuditDAOImpl.class);

    @Override
    public void log(AuditLog auditLog) {
        String sql = "INSERT INTO audit_logs (username, action, details, ip_address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, auditLog.getUsername());
            stmt.setString(2, auditLog.getAction());
            stmt.setString(3, auditLog.getDetails());
            stmt.setString(4, auditLog.getIpAddress());

            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Failed to write audit log to database: {}", e.getMessage(), e);
        }
    }

    @Override
    public List<AuditLog> findRecent(int limit) {
        List<AuditLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit <= 0 ? 50 : limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(new AuditLog(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("action"),
                            rs.getString("details"),
                            rs.getString("ip_address"),
                            rs.getTimestamp("timestamp")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to fetch recent audit logs: {}", e.getMessage(), e);
        }
        return logs;
    }
}
