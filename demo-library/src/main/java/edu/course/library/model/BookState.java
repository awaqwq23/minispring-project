package edu.course.library.model;

public enum BookState {
    AVAILABLE {
        @Override
        public BookState borrow() {
            return BORROWED;
        }
    },
    BORROWED {
        @Override
        public BookState returnBook() {
            return AVAILABLE;
        }
    },
    MAINTENANCE;

    public BookState borrow() {
        throw new IllegalStateException("Cannot borrow book in state " + this);
    }

    public BookState returnBook() {
        throw new IllegalStateException("Cannot return book in state " + this);
    }
}
