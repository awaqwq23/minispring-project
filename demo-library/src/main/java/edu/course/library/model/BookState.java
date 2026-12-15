package edu.course.library.model;

/**
 * 状态模式：每个枚举常量是一个具体状态，负责决定本状态下允许的动作及下一状态。
 *
 * <p>Context 是 {@link Book}，它把 borrow/returnBook 委托给当前状态对象；
 * 默认实现统一拒绝非法动作，具体状态只覆盖合法的转移。
 */
public enum BookState {
    // 可借状态：允许借出，转移到已借出状态
    AVAILABLE {
        @Override
        public BookState borrow() {
            return BORROWED;
        }
    },
    // 已借出状态：仅允许归还，回到可借状态
    BORROWED {
        @Override
        public BookState returnBook() {
            return AVAILABLE;
        }
    },
    // 维修状态：不覆盖任何动作，沿用默认拒绝行为
    MAINTENANCE;

    public BookState borrow() {
        throw new IllegalStateException("Cannot borrow book in state " + this);
    }

    public BookState returnBook() {
        throw new IllegalStateException("Cannot return book in state " + this);
    }
}
