package com.library.service;

import com.library.dao.MemberDAO;
import com.library.exception.DuplicateEmailException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberDAO memberDAO;

    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberService = new MemberServiceImpl(memberDAO);
    }

    @Test
    void createMember_Success() {
        Member member = new Member("Alice Smith", "alice@example.com", "123-456-7890", new Date(System.currentTimeMillis()));
        Member savedMember = new Member(1L, "Alice Smith", "alice@example.com", "123-456-7890", new Date(System.currentTimeMillis()), null, null);

        when(memberDAO.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(memberDAO.save(any(Member.class))).thenReturn(savedMember);

        Member result = memberService.createMember(member);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Alice Smith", result.getName());
        verify(memberDAO).save(member);
    }

    @Test
    void createMember_InvalidEmail_ThrowsValidationException() {
        Member member = new Member("Alice Smith", "invalid-email-format", "1234567890", new Date(System.currentTimeMillis()));

        ValidationException ex = assertThrows(ValidationException.class, () -> memberService.createMember(member));
        assertTrue(ex.getErrors().containsKey("email"));
        verify(memberDAO, never()).save(any());
    }

    @Test
    void createMember_DuplicateEmail_ThrowsDuplicateEmailException() {
        Member member = new Member("Alice Smith", "alice@example.com", "1234567890", new Date(System.currentTimeMillis()));
        Member existing = new Member(2L, "Other Alice", "alice@example.com", "999", new Date(System.currentTimeMillis()), null, null);

        when(memberDAO.findByEmail("alice@example.com")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateEmailException.class, () -> memberService.createMember(member));
        verify(memberDAO, never()).save(any());
    }

    @Test
    void getMemberById_NotFound_ThrowsException() {
        when(memberDAO.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MemberNotFoundException.class, () -> memberService.getMemberById(99L));
    }
}
