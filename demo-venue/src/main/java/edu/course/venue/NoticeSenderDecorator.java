package edu.course.venue;

/**
 * 装饰器模式：通知发送器装饰器基类（Decorator）。
 *
 * <p>角色对应：Component = {@link NoticeSender}，ConcreteComponent = 具体的通知渠道，
 * Decorator = 本类。它实现同一接口并持有同类型的 {@code inner}，从而可以在不修改
 * 原有渠道实现的情况下叠加职责。
 */
abstract class NoticeSenderDecorator implements NoticeSender {
    protected final NoticeSender inner;

    protected NoticeSenderDecorator(NoticeSender inner) {
        this.inner = inner;
    }

    @Override
    public void send(String recipient, String message) {
        inner.send(recipient, message);
    }
}
