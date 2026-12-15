package edu.course.library.notice;

public final class LegacySmsClient {
    private final SmsGatewayRecorder recorder;

    public LegacySmsClient(SmsGatewayRecorder recorder) {
        this.recorder = recorder;
    }

    public boolean pushText(String phone, String text) {
        return recorder.push(phone, text);
    }
}
