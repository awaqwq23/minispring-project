package edu.course.library.event;

import java.util.ArrayList;
import java.util.List;

/**
 * 观察者模式：具体观察者，记录借阅成功事件作为审计。
 */
public class AuditListener implements BorrowListener {
    private final List<BorrowSucceededEvent> events = new ArrayList<>();

    @Override
    public void onBorrow(BorrowSucceededEvent event) {
        events.add(event);
    }

    public List<BorrowSucceededEvent> events() {
        return List.copyOf(events);
    }
}
