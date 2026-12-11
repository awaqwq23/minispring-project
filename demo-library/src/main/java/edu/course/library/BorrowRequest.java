package edu.course.library;

import java.util.Objects;

public record BorrowRequest(String borrower, BorrowerType type, String bookId) {
    public BorrowRequest {
        Objects.requireNonNull(borrower);
        Objects.requireNonNull(type);
        Objects.requireNonNull(bookId);
    }
}
