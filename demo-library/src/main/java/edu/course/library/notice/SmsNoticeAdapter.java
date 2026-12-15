package edu.course.library.notice;

public class SmsNoticeAdapter implements NoticeSender {
    private final LegacySmsClient client;

    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = client;
    }

    public void send(String recipient, String message) {
        if (!client.pushText(recipient, message)) throw new NoticeDeliveryException(recipient);
    }
}
