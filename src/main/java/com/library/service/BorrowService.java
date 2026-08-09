package com.library.service;

import com.library.model.BorrowRecord;
import java.util.List;

/**
 * Service Layer Interface for borrowing and returning operations.
 * Defines business contracts and transaction management boundaries.
 */
public interface BorrowService {
    BorrowRecord issueBook(Long bookId, Long memberId, Integer rentalDays);
    BorrowRecord returnBook(Long borrowId);
    BorrowRecord getBorrowRecordById(Long id);
    List<BorrowRecord> getAllBorrowRecords();
    List<com.library.dto.BorrowHistoryDTO> getMemberBorrowHistory(Long memberId);
    List<com.library.dto.BorrowHistoryDTO> getBookBorrowHistory(Long bookId);
}
