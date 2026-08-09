package com.library.service;

import com.library.dto.PageResponse;
import com.library.model.Member;

/**
 * Service Layer Interface for Member business operations.
 * Defines domain business contracts and validation boundaries for Members.
 */
public interface MemberService {
    Member createMember(Member member);
    Member getMemberById(Long id);
    PageResponse<Member> getAllMembers(int page, int size, String sort, String order);
    PageResponse<Member> searchMembers(String queryStr, int page, int size, String sort, String order);
    Member updateMember(Long id, Member member);
    void deleteMember(Long id);
}
