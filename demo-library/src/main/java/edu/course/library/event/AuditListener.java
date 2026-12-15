package edu.course.library.event;

import java.util.ArrayList;
import java.util.List;

public class AuditListener implements BorrowListener {
    private final List<BorrowSucceededEvent> events = new ArrayList<>();

    public void onBorrow(BorrowSucceededEvent event) {
        events.add(event);
    }

    public List<BorrowSucceededEvent> events() {
        return List.copyOf(events);
    }
}
