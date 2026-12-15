package edu.course.library.notice;

/**
 * 适配器模式：被适配的旧接口（Adaptee），使用方不能直接依赖它。
 */
public final class LegacySmsClient {
    private final SmsGatewayRecorder recorder;

    public LegacySmsClient(SmsGatewayRecorder recorder) {
        this.recorder = recorder;
    }

    public boolean pushText(String phone, String text) {
        return recorder.push(phone, text);
    }
}
