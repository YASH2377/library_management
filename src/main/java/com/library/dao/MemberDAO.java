package com.library.dao;

import com.library.model.Member;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object (DAO) Interface for Member entities.
 * Defines standard CRUD contracts for library members.
 */
public interface MemberDAO {
    Member save(Member member);
    Optional<Member> findById(Long id);
    List<Member> findAll();
    boolean update(Member member);
    boolean deleteById(Long id);
}
