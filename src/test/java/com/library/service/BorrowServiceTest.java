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
}
