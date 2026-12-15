package edu.course.library.notice;

/**
 * 适配器模式：对象适配器（Adapter）。
 *
 * <p>角色对应：Target = {@link NoticeSender}，Adaptee = {@link LegacySmsClient}，本类实现
 * Target 并持有 Adaptee，把 {@code send(recipient, message)} 翻译为
 * {@code pushText(phone, text)}，同时把布尔失败结果转换为统一异常。
 */
public class SmsNoticeAdapter implements NoticeSender {
    private final LegacySmsClient client;

    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = client;
    }

    @Override
    public void send(String recipient, String message) {
        if (!client.pushText(recipient, message)) throw new NoticeDeliveryException(recipient);
    }
}
