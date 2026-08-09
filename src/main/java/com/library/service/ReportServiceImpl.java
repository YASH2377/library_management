package com.library.service;

import com.library.config.AppConfig;
import com.library.dao.ReportDAO;
import com.library.dao.ReportDAOImpl;
import com.library.dto.BorrowHistoryDTO;
import com.library.dto.MostBorrowedBookDTO;
import com.library.dto.ReportSummaryDTO;

import java.util.List;

/**
 * Implementation of ReportService.
 * Encapsulates business logic for library analytics and reporting.
 */
public class ReportServiceImpl implements ReportService {

    private final ReportDAO reportDAO;

    public ReportServiceImpl() {
        this.reportDAO = new ReportDAOImpl();
    }

    public ReportServiceImpl(ReportDAO reportDAO) {
        this.reportDAO = reportDAO;
    }

    @Override
    public List<MostBorrowedBookDTO> getMostBorrowedBooks(int limit) {
        return reportDAO.getMostBorrowedBooks(limit <= 0 ? 5 : limit);
    }

    @Override
    public List<BorrowHistoryDTO> getCurrentlyBorrowedBooks() {
        return reportDAO.getCurrentlyBorrowedBooks();
    }

    @Override
    public List<BorrowHistoryDTO> getOverdueBooks() {
        double finePerDay = AppConfig.getFinePerDay();
        return reportDAO.getOverdueBooks(finePerDay);
    }

    @Override
    public ReportSummaryDTO getTotalActiveMembers() {
        return reportDAO.getTotalActiveMembers();
    }
}
