package edu.course.library.policy;

public class StudentPolicy implements BorrowPolicy {
    public int days() {
        return 14;
    }
}
