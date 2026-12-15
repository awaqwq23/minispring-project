package edu.course.venue;

import java.util.ArrayList;
import java.util.List;

/**
 * 策略模式：邮件通知的具体策略。
 */
public final class EmailNoticeSender implements NoticeSender {
    public record Notice(String recipient, String message) {}

    private final List<Notice> notices = new ArrayList<>();

    public EmailNoticeSender() {}

    @Override
    public void send(String recipient, String message) {
        notices.add(new Notice(recipient, message));
    }

    public List<Notice> getNotices() {
        return List.copyOf(notices);
    }
}
