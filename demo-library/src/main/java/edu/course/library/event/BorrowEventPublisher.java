package edu.course.library.event;

import java.util.ArrayList;
import java.util.List;

/**
 * 观察者模式：主题（Subject）/发布者，维护观察者名单并在借阅成功后同步广播事件。
 */
public class BorrowEventPublisher {
    private final List<BorrowListener> listeners = new ArrayList<>();
    private int published;

    public void addListener(BorrowListener listener) {
        listeners.add(listener);
    }

    public void publish(BorrowSucceededEvent event) {
        published++;
        for (BorrowListener listener : List.copyOf(listeners)) listener.onBorrow(event);
    }

    public int publishedCount() {
        return published;
    }
}
