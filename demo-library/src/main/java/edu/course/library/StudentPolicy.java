package edu.course.library;

public class StudentPolicy implements BorrowPolicy {
    public int days() {
        return 14;
    }
}
