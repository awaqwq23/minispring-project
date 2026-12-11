package edu.course.library;

public class NoticeListener implements BorrowListener {
    private final NoticeSender sender;
    private int received;

    public NoticeListener(NoticeSender sender) {
        this.sender = sender;
    }

    public void onBorrow(BorrowSucceededEvent event) {
        received++;
        BorrowRecord record = event.record();
        sender.send(
                record.borrower(),
                "Borrowed " + record.bookId() + " for " + record.days() + " days");
    }

    public int receivedCount() {
        return received;
    }
}
