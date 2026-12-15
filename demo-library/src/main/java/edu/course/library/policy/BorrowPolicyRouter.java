package edu.course.library.policy;

import edu.course.library.model.BorrowerType;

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
