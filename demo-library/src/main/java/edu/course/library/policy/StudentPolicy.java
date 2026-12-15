package edu.course.library.policy;

/**
 * 策略模式：学生借期具体策略。
 */
public class StudentPolicy implements BorrowPolicy {
    @Override
    public int days() {
        return 14;
    }
}
