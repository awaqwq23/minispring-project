package edu.course.library.event;

import edu.course.library.model.BorrowRecord;
import edu.course.library.notice.NoticeSender;

/**
 * 观察者模式：具体观察者，收到借阅成功事件后通过通知渠道策略发送通知。
 */
public class NoticeListener implements BorrowListener {
    private final NoticeSender sender;
    private int received;

    public NoticeListener(NoticeSender sender) {
        this.sender = sender;
    }

    @Override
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
