package com.library.service;

import com.library.dao.ReportDAO;
import com.library.dto.BorrowHistoryDTO;
import com.library.dto.MostBorrowedBookDTO;
import com.library.dto.ReportSummaryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReportServiceTest {

    private ReportDAO reportDAO;
    private ReportServiceImpl reportService;

    @BeforeEach
    public void setUp() {
        reportDAO = Mockito.mock(ReportDAO.class);
        reportService = new ReportServiceImpl(reportDAO);
    }

    @Test
    public void testGetMostBorrowedBooks() {
        MostBorrowedBookDTO dto = new MostBorrowedBookDTO(1L, "Effective Java", "Joshua Bloch", "9780134685991", 10L);
        when(reportDAO.getMostBorrowedBooks(5)).thenReturn(List.of(dto));

        List<MostBorrowedBookDTO> result = reportService.getMostBorrowedBooks(5);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Effective Java", result.get(0).getTitle());
        assertEquals(10L, result.get(0).getBorrowCount());
        verify(reportDAO, times(1)).getMostBorrowedBooks(5);
    }

    @Test
    public void testGetCurrentlyBorrowedBooks() {
        BorrowHistoryDTO history = new BorrowHistoryDTO(
                100L, 1L, "Effective Java", "9780134685991",
                1L, "John Doe", "john@example.com",
                Date.valueOf("2026-08-01"), Date.valueOf("2026-08-15"), null,
                "ISSUED", 0.0, null
        );
        when(reportDAO.getCurrentlyBorrowedBooks()).thenReturn(List.of(history));

        List<BorrowHistoryDTO> result = reportService.getCurrentlyBorrowedBooks();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ISSUED", result.get(0).getStatus());
        verify(reportDAO, times(1)).getCurrentlyBorrowedBooks();
    }

    @Test
    public void testGetOverdueBooks() {
        BorrowHistoryDTO overdue = new BorrowHistoryDTO(
                101L, 2L, "Clean Code", "9780132350884",
                2L, "Alice Smith", "alice@example.com",
                Date.valueOf("2026-07-01"), Date.valueOf("2026-07-15"), null,
                "ISSUED", 10.0, null
        );
        when(reportDAO.getOverdueBooks(anyDouble())).thenReturn(List.of(overdue));

        List<BorrowHistoryDTO> result = reportService.getOverdueBooks();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10.0, result.get(0).getFine());
        verify(reportDAO, times(1)).getOverdueBooks(anyDouble());
    }

    @Test
    public void testGetTotalActiveMembers() {
        ReportSummaryDTO summary = new ReportSummaryDTO("totalActiveMembers", 15L);
        when(reportDAO.getTotalActiveMembers()).thenReturn(summary);

        ReportSummaryDTO result = reportService.getTotalActiveMembers();

        assertNotNull(result);
        assertEquals("totalActiveMembers", result.getMetric());
        assertEquals(15L, result.getValue());
        verify(reportDAO, times(1)).getTotalActiveMembers();
    }
}
