package com.library.service;

import com.library.dto.BorrowHistoryDTO;
import com.library.dto.MostBorrowedBookDTO;
import com.library.dto.ReportSummaryDTO;

import java.util.List;

/**
 * Service Layer Interface for advanced reporting and analytics operations.
 */
public interface ReportService {
    List<MostBorrowedBookDTO> getMostBorrowedBooks(int limit);
    List<BorrowHistoryDTO> getCurrentlyBorrowedBooks();
    List<BorrowHistoryDTO> getOverdueBooks();
    ReportSummaryDTO getTotalActiveMembers();
}
