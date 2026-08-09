package com.library.service;

import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.dto.PageResponse;
import com.library.exception.DuplicateEmailException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Member;

import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Implementation of MemberService.
 * Handles business validation, email regex verification, duplicate email checks, and delegates to MemberDAO.
 */
public class MemberServiceImpl implements MemberService {

    private final MemberDAO memberDAO;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public MemberServiceImpl() {
        this.memberDAO = new MemberDAOImpl();
    }

    public MemberServiceImpl(MemberDAO memberDAO) {
        this.memberDAO = memberDAO;
    }

    @Override
    public Member createMember(Member member) {
        validateMember(member);

        Optional<Member> existingOpt = memberDAO.findByEmail(member.getEmail());
        if (existingOpt.isPresent()) {
            throw new DuplicateEmailException("Email '" + member.getEmail() + "' is already registered to another member.");
        }

        if (member.getMembershipDate() == null) {
            member.setMembershipDate(new Date(System.currentTimeMillis()));
        }

        return memberDAO.save(member);
    }

    @Override
    public Member getMemberById(Long id) {
        return memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
    }

    @Override
    public PageResponse<Member> getAllMembers(int page, int size, String sort, String order) {
        return memberDAO.findAll(page, size, sort, order);
    }

    @Override
    public PageResponse<Member> searchMembers(String queryStr, int page, int size, String sort, String order) {
        return memberDAO.search(queryStr, page, size, sort, order);
    }

    @Override
    public Member updateMember(Long id, Member member) {
        memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );

        validateMember(member);
        member.setId(id);

        Optional<Member> existingOpt = memberDAO.findByEmail(member.getEmail());
        if (existingOpt.isPresent() && !existingOpt.get().getId().equals(id)) {
            throw new DuplicateEmailException("Email '" + member.getEmail() + "' is already registered to another member.");
        }

        if (member.getMembershipDate() == null) {
            member.setMembershipDate(new Date(System.currentTimeMillis()));
        }

        memberDAO.update(member);
        return getMemberById(id);
    }

    @Override
    public void deleteMember(Long id) {
        memberDAO.findById(id).orElseThrow(
            () -> new MemberNotFoundException("Member not found with ID: " + id)
        );
        memberDAO.deleteById(id);
    }

    private void validateMember(Member member) {
        if (member == null) {
            throw new ValidationException("Member request payload cannot be null.");
        }

        Map<String, String> errors = new LinkedHashMap<>();

        if (member.getName() == null || member.getName().trim().isEmpty()) {
            errors.put("name", "Member name is required.");
        }
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            errors.put("email", "Member email is required.");
        } else if (!EMAIL_PATTERN.matcher(member.getEmail().trim()).matches()) {
            errors.put("email", "Invalid email format: " + member.getEmail());
        }

        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed", errors);
        }
    }
}
