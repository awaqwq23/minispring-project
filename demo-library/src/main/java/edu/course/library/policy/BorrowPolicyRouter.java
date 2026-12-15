package edu.course.library.policy;

import edu.course.library.model.BorrowerType;

import edu.course.minispring.Qualifier;

/**
 * 策略模式的上下文/选择器：根据读者类型选择对应的 {@link BorrowPolicy} 策略。
 *
 * <p>字段和构造器均面向 BorrowPolicy 抽象，而不是具体策略类，后续新增读者类型时
 * 只需增加策略实现并调整选择逻辑。
 */
public class BorrowPolicyRouter {
    private final BorrowPolicy student;
    private final BorrowPolicy teacher;

    public BorrowPolicyRouter(
            @Qualifier("studentPolicy") BorrowPolicy student,
            @Qualifier("teacherPolicy") BorrowPolicy teacher) {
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
