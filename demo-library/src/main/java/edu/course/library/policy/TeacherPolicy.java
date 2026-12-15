package edu.course.library.policy;

/**
 * 策略模式：教师借期具体策略。
 */
public class TeacherPolicy implements BorrowPolicy {
    @Override
    public int days() {
        return 30;
    }
}
