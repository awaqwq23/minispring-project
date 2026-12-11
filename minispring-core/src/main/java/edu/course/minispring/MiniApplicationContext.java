package edu.course.minispring;

import java.util.Objects;
import java.util.function.Consumer;

public final class MiniApplicationContext implements AutoCloseable, BeanFactory {
    private enum State {
        NEW,
        RUNNING,
        CLOSED
    }

    private State state = State.NEW;
    private final BeanDefinitionRegistry registry = new BeanDefinitionRegistry();
    private final DefaultBeanFactory factory;
    private final MetricsBeanFactory external;

    public MiniApplicationContext() {
        this(System.out::println);
    }

    public MiniApplicationContext(Consumer<String> trace) {
        factory =
                new DefaultBeanFactory(
                        registry,
                        () -> require(State.RUNNING),
                        new ProxyFactory(Objects.requireNonNull(trace)));
        external = new MetricsBeanFactory(factory);
    }

    public void register(String name, Class<?> type, ScopeType scope) {
        require(State.NEW);
        registry.register(
                new BeanDefinition(
                        name, Objects.requireNonNull(type), Objects.requireNonNull(scope)));
    }

    public void start() {
        require(State.NEW);
        state = State.RUNNING;
    }

    private void require(State expected) {
        if (state != expected)
            throw new IllegalStateException("Expected " + expected + ", was " + state);
    }

    public Object getBean(String name) {
        return external.getBean(name);
    }

    public <T> T getBean(Class<T> type) {
        return external.getBean(type);
    }

    public BeanAccessStats getBeanAccessStats() {
        return external.snapshot();
    }

    @Override
    public void close() {
        if (state == State.CLOSED) return;
        state = State.CLOSED;
        registry.clear();
        factory.close();
    }
}
