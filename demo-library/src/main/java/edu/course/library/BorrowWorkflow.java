package edu.course.library;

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
