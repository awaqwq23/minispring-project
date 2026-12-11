package edu.course.library;

public class BorrowPolicyRouter {
    private final StudentPolicy student;
    private final TeacherPolicy teacher;

    public BorrowPolicyRouter(StudentPolicy student, TeacherPolicy teacher) {
        this.student = student;
        this.teacher = teacher;
    }

    public BorrowPolicy select(BorrowerType type) {
        return switch (type) {
            case STUDENT -> student;
            case TEACHER -> teacher;
        };
    }
}
