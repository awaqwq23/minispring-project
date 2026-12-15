package edu.course.venue;

import edu.course.minispring.Qualifier;

/**
 * 装饰器模式：通知发送计数装饰器（ConcreteDecorator）。
 *
 * <p>委托内层 {@link NoticeSender} 完成真正的发送，再记录成功发送次数；对
 * {@link VenueService} 而言它仍然是同一个 {@link NoticeSender} 策略接口。
 */
public final class CountingNoticeSender extends NoticeSenderDecorator {
    private int sentCount;

    public CountingNoticeSender(@Qualifier("emailSender") NoticeSender inner) {
        super(inner);
    }

    @Override
    public void send(String recipient, String message) {
        super.send(recipient, message);
        sentCount++;
    }

    public int sentCount() {
        return sentCount;
    }
}
