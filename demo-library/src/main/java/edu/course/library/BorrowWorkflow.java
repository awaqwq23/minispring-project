package edu.course.library;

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
