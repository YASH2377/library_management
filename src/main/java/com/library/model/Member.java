package com.library.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Domain model representing a Member entity in the Library System.
 * Corresponds directly to the `members` table in MySQL.
 * 
 * Educational Notes:
 * - Date vs Timestamp: java.sql.Date maps MySQL DATE (membership_date), java.sql.Timestamp maps TIMESTAMP (created_at, updated_at).
 * - Encapsulation: Fields are private, accessed exclusively through public getters and setters.
 */
public class Member {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private Date membershipDate;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Default No-Arg Constructor
    public Member() {}

    // Creation Constructor (used when inserting a NEW member)
    public Member(String name, String email, String phone, Date membershipDate) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membershipDate = membershipDate;
    }

    // Full Constructor (used when fetching from Database)
    public Member(Long id, String name, String email, String phone, Date membershipDate, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membershipDate = membershipDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Date getMembershipDate() { return membershipDate; }
    public void setMembershipDate(Date membershipDate) { this.membershipDate = membershipDate; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Member{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", membershipDate=" + membershipDate +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
