package com.library.util;

import com.library.dao.AuditDAO;
import com.library.dao.AuditDAOImpl;
import com.library.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Audit Logger Utility for structured application logging and database audit trail.
 */
public class AuditLogger {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogger.class);
    private static final AuditDAO auditDAO = new AuditDAOImpl();

    public static void audit(String username, String action, String details, String ipAddress) {
        logger.info("[AUDIT] User='{}' | Action='{}' | Details='{}' | IP='{}'",
                username != null ? username : "ANONYMOUS",
                action,
                details != null ? details : "N/A",
                ipAddress != null ? ipAddress : "UNKNOWN");

        try {
            AuditLog log = new AuditLog(username, action, details, ipAddress);
            auditDAO.log(log);
        } catch (Exception e) {
            logger.error("Audit logging error: {}", e.getMessage());
        }
    }
}
