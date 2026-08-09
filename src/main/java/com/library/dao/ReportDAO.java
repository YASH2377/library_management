package com.library.dao;

import com.library.dto.BorrowHistoryDTO;
import com.library.dto.MostBorrowedBookDTO;
import com.library.dto.ReportSummaryDTO;

import java.util.List;

/**
 * Data Access Object Interface for library reporting queries.
 */
public interface ReportDAO {
    List<MostBorrowedBookDTO> getMostBorrowedBooks(int limit);
    List<BorrowHistoryDTO> getCurrentlyBorrowedBooks();
    List<BorrowHistoryDTO> getOverdueBooks(double finePerDay);
    ReportSummaryDTO getTotalActiveMembers();
}
