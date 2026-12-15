package edu.course.library;

import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRequest;

public interface LibraryOperations {
    BorrowRecord borrow(BorrowRequest request);

    void returnBook(String bookId);
}
