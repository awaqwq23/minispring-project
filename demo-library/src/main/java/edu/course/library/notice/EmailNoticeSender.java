package edu.course.library.notice;

import java.util.ArrayList;
import java.util.List;

/**
 * 通知目标接口的邮件实现（邮件策略）。
 */
public class EmailNoticeSender implements NoticeSender {
    private final List<Notice> notices = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        notices.add(new Notice(recipient, message));
    }

    public List<Notice> notices() {
        return List.copyOf(notices);
    }
}
