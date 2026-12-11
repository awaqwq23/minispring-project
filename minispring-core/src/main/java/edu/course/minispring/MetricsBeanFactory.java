package edu.course.minispring;

import java.util.function.Supplier;

final class MetricsBeanFactory implements BeanFactory {
    private final BeanFactory delegate;
    private long success;
    private long failure;

    MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = delegate;
    }

    public Object getBean(String name) {
        return count(() -> delegate.getBean(name));
    }

    public <T> T getBean(Class<T> type) {
        return count(() -> delegate.getBean(type));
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
