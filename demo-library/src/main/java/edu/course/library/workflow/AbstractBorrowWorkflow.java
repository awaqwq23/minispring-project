package edu.course.library.workflow;

import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.event.BorrowSucceededEvent;
import edu.course.library.model.Book;
import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRecordStore;
import edu.course.library.model.BorrowRequest;

public abstract class AbstractBorrowWorkflow {
    private final BookStore books;
    private final BorrowRecordStore records;
    private final BorrowEventPublisher publisher;

    protected AbstractBorrowWorkflow(
            BookStore books, BorrowRecordStore records, BorrowEventPublisher publisher) {
        this.books = books;
        this.records = records;
        this.publisher = publisher;
    }

    public final BorrowRecord borrow(BorrowRequest request) {
        Book book = books.get(request.bookId());
        int days = book.borrow(() -> loanDays(request));
        BorrowRecord record = new BorrowRecord(request.borrower(), book.id(), days);
        records.add(record);
        publisher.publish(new BorrowSucceededEvent(record));
        return record;
    }

    protected abstract int loanDays(BorrowRequest request);
}
