package com.library.dto;

/**
 * Data Transfer Object (DTO) for borrowing a book request payload.
 * Parsed from incoming JSON body in POST /api/borrow requests.
 */
public class BorrowRequest {
    private Long bookId;
    private Long memberId;
    private Integer rentalDays; // Optional, defaults to 14 if null/omitted

    public BorrowRequest() {}

    public BorrowRequest(Long bookId, Long memberId, Integer rentalDays) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.rentalDays = rentalDays;
    }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public Integer getRentalDays() { return rentalDays; }
    public void setRentalDays(Integer rentalDays) { this.rentalDays = rentalDays; }

    @Override
    public String toString() {
        return "BorrowRequest{" +
                "bookId=" + bookId +
                ", memberId=" + memberId +
                ", rentalDays=" + rentalDays +
                '}';
    }
}
