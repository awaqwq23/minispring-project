package edu.course.library.notice;

public class NoticeDeliveryException extends RuntimeException {
    public NoticeDeliveryException(String recipient) {
        super("SMS delivery failed: " + recipient);
    }
}
