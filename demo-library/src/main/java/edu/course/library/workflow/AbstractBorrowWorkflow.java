package edu.course.library.workflow;

import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.event.BorrowSucceededEvent;
import edu.course.library.model.Book;
import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRecordStore;
import edu.course.library.model.BorrowRequest;

/**
 * 模板方法模式：定义借阅流程的固定骨架。
 *
 * <p>{@link #borrow} 是模板方法，固定“查书 → 检查状态并借出 → 保存记录 → 发布事件”
 * 的步骤顺序；{@link #loanDays} 是可变的抽象步骤，由子类实现。
 */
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
        // 先由图书状态确认允许借出，才计算借期并更新状态，非法状态不会触发后续步骤。
        int days = book.borrow(() -> loanDays(request));
        BorrowRecord record = new BorrowRecord(request.borrower(), book.id(), days);
        records.add(record);
        publisher.publish(new BorrowSucceededEvent(record));
        return record;
    }

    protected abstract int loanDays(BorrowRequest request);
}
