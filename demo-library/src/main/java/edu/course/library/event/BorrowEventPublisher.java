package edu.course.library.event;

import java.util.ArrayList;
import java.util.List;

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
