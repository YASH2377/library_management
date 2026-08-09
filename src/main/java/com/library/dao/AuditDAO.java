package com.library.dao;

import com.library.model.AuditLog;

import java.util.List;

/**
 * Data Access Object Interface for Audit Log persistence.
 */
public interface AuditDAO {
    void log(AuditLog auditLog);
    List<AuditLog> findRecent(int limit);
}
