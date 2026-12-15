package edu.course.library;

import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRequest;
import edu.course.library.workflow.BorrowWorkflow;
import edu.course.minispring.Monitored;

public class LibraryService implements LibraryOperations {
    private final BorrowWorkflow workflow;
    private final BookStore books;

    public LibraryService(BorrowWorkflow workflow, BookStore books) {
        this.workflow = workflow;
        this.books = books;
    }

    @Monitored
    public BorrowRecord borrow(BorrowRequest request) {
        return workflow.borrow(request);
    }

    public void returnBook(String bookId) {
        books.get(bookId).returnBook();
    }
}
