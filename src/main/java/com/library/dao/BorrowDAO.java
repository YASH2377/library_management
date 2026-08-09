package com.library.dao;

import com.library.model.BorrowRecord;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) Interface for BorrowRecord entities.
 * Defines persistence contracts for borrowing operations.
 */
public interface BorrowDAO {
    BorrowRecord save(Connection conn, BorrowRecord record);
    boolean update(Connection conn, BorrowRecord record);
    Optional<BorrowRecord> findById(Long id);
    Optional<BorrowRecord> findById(Connection conn, Long id);
    List<BorrowRecord> findAll();
}
