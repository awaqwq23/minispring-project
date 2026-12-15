package edu.course.minispring;

import java.util.function.Supplier;

/**
 * 装饰器模式：在 BeanFactory 外层透明地叠加访问统计。
 *
 * <p>角色对应：Component = {@link BeanFactory}，ConcreteComponent = {@link DefaultBeanFactory}，
 * Decorator = 本类。它实现同一接口并持有同类型的 {@code inner}，只统计外部 {@code getBean}
 * 请求；容器内部递归装配依赖走的是 {@link DefaultBeanFactory}，不会重复计数。
 */
final class MetricsBeanFactory implements BeanFactory {
    private final BeanFactory inner;
    private long success;
    private long failure;

    MetricsBeanFactory(BeanFactory inner) {
        this.inner = inner;
    }

    @Override
    public Object getBean(String name) {
        return count(() -> inner.getBean(name));
    }

    @Override
    public <T> T getBean(Class<T> type) {
        return count(() -> inner.getBean(type));
    }

    private <T> T count(Supplier<T> request) {
        try {
            T bean = request.get();
            success++;
            return bean;
        } catch (RuntimeException | Error e) {
            failure++;
            throw e;
        }
    }

    BeanAccessStats snapshot() {
        return new BeanAccessStats(success + failure, success, failure);
    }
}
