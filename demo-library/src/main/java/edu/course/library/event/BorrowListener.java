package edu.course.library.event;

public interface BorrowListener {
    void onBorrow(BorrowSucceededEvent event);
}
