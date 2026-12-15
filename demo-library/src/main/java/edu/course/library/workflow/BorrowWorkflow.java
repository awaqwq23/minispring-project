package edu.course.library.workflow;

import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecordStore;
import edu.course.library.model.BorrowRequest;
import edu.course.library.policy.BorrowPolicyRouter;

/**
 * 模板方法模式：具体子类，实现可变步骤 {@link #loanDays}。
 */
public class BorrowWorkflow extends AbstractBorrowWorkflow {
    private final BorrowPolicyRouter policies;

    public BorrowWorkflow(
            BookStore books,
            BorrowRecordStore records,
            BorrowEventPublisher publisher,
            BorrowPolicyRouter policies) {
        super(books, records, publisher);
        this.policies = policies;
    }

    @Override
    protected int loanDays(BorrowRequest request) {
        return policies.select(request.type()).days();
    }
}
