package edu.course.venue;

import edu.course.minispring.Qualifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 装饰器模式：通知审计装饰器（ConcreteDecorator）。
 *
 * <p>与 {@link CountingNoticeSender} 一起构成装饰器链：本类在最外层记录通知审计，
 * 计数装饰器在中间统计发送次数，最内层仍是原始邮件发送器。每层都实现
 * {@link NoticeSender}，因此可以按任意顺序叠加而不影响业务服务。
 */
public final class AuditNoticeSender extends NoticeSenderDecorator {
    public record Entry(String recipient, String message) {}

    private final List<Entry> entries = new ArrayList<>();

    public AuditNoticeSender(@Qualifier("countedNotice") NoticeSender inner) {
        super(inner);
    }

    @Override
    public void send(String recipient, String message) {
        super.send(recipient, message);
        entries.add(new Entry(recipient, message));
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }
}
