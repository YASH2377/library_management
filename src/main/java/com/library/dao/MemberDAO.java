package com.library.dao;

import com.library.dto.PageResponse;
import com.library.model.Member;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) Interface for Member entities.
 * Defines standard CRUD contracts for library members.
 */
public interface MemberDAO {
    Member save(Member member);
    Optional<Member> findById(Long id);
    Optional<Member> findById(Connection conn, Long id);
    Optional<Member> findByEmail(String email);
    List<Member> findAll();
    PageResponse<Member> findAll(int page, int size, String sort, String order);
    PageResponse<Member> search(String queryStr, int page, int size, String sort, String order);
    boolean update(Member member);
    boolean deleteById(Long id);
}
