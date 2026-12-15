package edu.course.venue;

/**
 * 策略模式：通知渠道策略接口。
 *
 * <p>业务服务只依赖本接口；站内信和邮件是可替换的具体策略。
 */
public interface NoticeSender {
    void send(String recipient, String message);
}
