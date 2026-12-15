package edu.course.library.event;

/**
 * 观察者模式：观察者（Observer）接口。
 */
public interface BorrowListener {
    void onBorrow(BorrowSucceededEvent event);
}
