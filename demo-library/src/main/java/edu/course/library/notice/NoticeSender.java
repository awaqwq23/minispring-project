package edu.course.library.notice;

/**
 * 适配器模式：通知目标（Target）接口。
 *
 * <p>业务只依赖这个统一契约；旧短信客户端通过 {@link SmsNoticeAdapter} 适配到本接口。
 */
public interface NoticeSender {
    void send(String recipient, String message);
}
