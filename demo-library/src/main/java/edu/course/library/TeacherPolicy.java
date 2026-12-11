package edu.course.library;

public class TeacherPolicy implements BorrowPolicy {
    public int days() {
        return 30;
    }
}
