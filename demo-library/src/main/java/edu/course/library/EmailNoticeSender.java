package edu.course.library;

import java.util.ArrayList;
import java.util.List;

public class EmailNoticeSender implements NoticeSender {
    private final List<Notice> notices = new ArrayList<>();

    public void send(String recipient, String message) {
        notices.add(new Notice(recipient, message));
    }

    public List<Notice> notices() {
        return List.copyOf(notices);
    }
}
