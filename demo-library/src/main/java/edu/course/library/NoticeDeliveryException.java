package edu.course.library;

public class NoticeDeliveryException extends RuntimeException {
    public NoticeDeliveryException(String recipient) {
        super("SMS delivery failed: " + recipient);
    }
}
