package edu.course.library.notice;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SmsGatewayRecorder {
    private final List<Notice> calls = new ArrayList<>();
    private final Set<String> failedPhones = new HashSet<>();

    public void failFor(String phone) {
        failedPhones.add(phone);
    }

    boolean push(String phone, String text) {
        calls.add(new Notice(phone, text));
        return !failedPhones.contains(phone);
    }

    public List<Notice> calls() {
        return List.copyOf(calls);
    }
}
