package edu.course.library.policy;

public class TeacherPolicy implements BorrowPolicy {
    public int days() {
        return 30;
    }
}
