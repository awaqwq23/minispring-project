package edu.course.library.model;

import java.util.Objects;
import java.util.function.IntSupplier;

/**
 * 状态模式的 Context：持有当前 {@link BookState}，把状态相关动作委托给当前状态。
 */
public class Book {
    private final String id;
    private BookState state;

    public Book(String id, BookState state) {
        this.id = Objects.requireNonNull(id);
        this.state = Objects.requireNonNull(state);
    }

    public String id() {
        return id;
    }

    public BookState state() {
        return state;
    }

    public int borrow(IntSupplier calculateDays) {
        BookState next = state.borrow();
        int days = calculateDays.getAsInt();
        state = next;
        return days;
    }

    public void returnBook() {
        state = state.returnBook();
    }
}
