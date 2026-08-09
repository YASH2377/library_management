package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.BorrowDAO;
import com.library.dao.MemberDAO;
import com.library.exception.BorrowRecordNotFoundException;
import com.library.model.BorrowRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {

    @Mock
    private BorrowDAO borrowDAO;

    @Mock
    private BookDAO bookDAO;

    @Mock
    private MemberDAO memberDAO;

    private BorrowService borrowService;

    @BeforeEach
    void setUp() {
        borrowService = new BorrowServiceImpl(borrowDAO, bookDAO, memberDAO);
    }

    @Test
    void getBorrowRecordById_Success() {
        BorrowRecord record = new BorrowRecord(1L, 10L, 20L, Date.valueOf(LocalDate.now()), Date.valueOf(LocalDate.now().plusDays(14)), null, "ISSUED", 0.0, null);
        when(borrowDAO.findById(1L)).thenReturn(Optional.of(record));

        BorrowRecord result = borrowService.getBorrowRecordById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ISSUED", result.getStatus());
    }

    @Test
    void getBorrowRecordById_NotFound_ThrowsException() {
        when(borrowDAO.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BorrowRecordNotFoundException.class, () -> borrowService.getBorrowRecordById(99L));
    }

    @Test
    void getMemberBorrowHistory_Success() {
        com.library.model.Member member = new com.library.model.Member("John Doe", "john@example.com", "123", Date.valueOf(LocalDate.now()));
        member.setId(1L);
        when(memberDAO.findById(1L)).thenReturn(Optional.of(member));

        com.library.dto.BorrowHistoryDTO history = new com.library.dto.BorrowHistoryDTO(
                1L, 10L, "Effective Java", "9780134685991",
                1L, "John Doe", "john@example.com",
                Date.valueOf(LocalDate.now()), Date.valueOf(LocalDate.now().plusDays(14)), null,
                "ISSUED", 0.0, null
        );
        when(borrowDAO.findHistoryByMemberId(1L)).thenReturn(java.util.List.of(history));

        java.util.List<com.library.dto.BorrowHistoryDTO> result = borrowService.getMemberBorrowHistory(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Effective Java", result.get(0).getBookTitle());
    }

    @Test
    void getBookBorrowHistory_Success() {
        com.library.model.Book book = new com.library.model.Book("Effective Java", "Joshua Bloch", "9780134685991", "Programming", 5, 5);
        book.setId(10L);
        when(bookDAO.findById(10L)).thenReturn(Optional.of(book));

        com.library.dto.BorrowHistoryDTO history = new com.library.dto.BorrowHistoryDTO(
                1L, 10L, "Effective Java", "9780134685991",
                1L, "John Doe", "john@example.com",
                Date.valueOf(LocalDate.now()), Date.valueOf(LocalDate.now().plusDays(14)), null,
                "ISSUED", 0.0, null
        );
        when(borrowDAO.findHistoryByBookId(10L)).thenReturn(java.util.List.of(history));

        java.util.List<com.library.dto.BorrowHistoryDTO> result = borrowService.getBookBorrowHistory(10L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getMemberName());
    }
}
