package edu.course.library;

import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecord;
import edu.course.library.model.BorrowRequest;
import edu.course.library.workflow.BorrowWorkflow;
import edu.course.minispring.Monitored;

/**
 * 图书借阅业务服务。
 *
 * <p>实现 {@link LibraryOperations} 这一代理 Subject 接口，是代理模式中的 RealSubject；
 * borrow 方法上的 {@link Monitored} 使外部通过接口调用时进入代理拦截器链。
 */
public class LibraryService implements LibraryOperations {
    private final BorrowWorkflow workflow;
    private final BookStore books;

    public LibraryService(BorrowWorkflow workflow, BookStore books) {
        this.workflow = workflow;
        this.books = books;
    }

    @Override
    @Monitored
    public BorrowRecord borrow(BorrowRequest request) {
        return workflow.borrow(request);
    }

    @Override
    public void returnBook(String bookId) {
        books.get(bookId).returnBook();
    }
}
