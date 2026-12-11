package edu.course.minispring;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Parameter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

final class DefaultBeanFactory implements BeanFactory {
    private final BeanDefinitionRegistry registry;
    private final Runnable requireRunning;
    private final ProxyFactory proxies;
    private final Deque<String> creating = new ArrayDeque<>();
    private final SingletonScope singletons = new SingletonScope();
    private final Map<ScopeType, Scope> scopes =
            Map.of(ScopeType.SINGLETON, singletons, ScopeType.PROTOTYPE, new PrototypeScope());

    DefaultBeanFactory(
            BeanDefinitionRegistry registry, Runnable requireRunning, ProxyFactory proxies) {
        this.registry = registry;
        this.requireRunning = requireRunning;
        this.proxies = proxies;
    }

    public Object getBean(String name) {
        requireRunning.run();
        return resolve(registry.named(name));
    }

    public <T> T getBean(Class<T> type) {
        requireRunning.run();
        return type.cast(dependency(type, null));
    }

    private Object dependency(Class<?> type, Qualifier qualifier) {
        var definition = registry.select(type, qualifier);
        Object exposed = resolve(definition);
        if (!type.isInstance(exposed)) {
            throw new IllegalStateException(
                    "JDK proxy for "
                            + definition.name()
                            + " cannot be used as "
                            + type.getName()
                            + ". Request its business interface.");
        }
        return exposed;
    }

    private Object resolve(BeanDefinition bean) {
        return scopes.get(bean.scope()).get(bean.name(), () -> create(bean));
    }

    private BeanInstance create(BeanDefinition bean) {
        if (creating.contains(bean.name())) {
            throw new IllegalStateException(
                    "Cycle: " + String.join(" -> ", creating) + " -> " + bean.name());
        }
        creating.addLast(bean.name());
        try {
            var constructors = bean.type().getConstructors();
            if (constructors.length != 1) {
                throw new IllegalStateException(
                        bean.name() + " requires exactly one public constructor");
            }
            var constructor = constructors[0];
            var parameters = constructor.getParameters();
            Object[] args = new Object[parameters.length];
            for (int i = 0; i < args.length; i++) {
                Parameter p = parameters[i];
                args[i] = dependency(p.getType(), p.getAnnotation(Qualifier.class));
            }
            Object target = constructor.newInstance(args);
            Lifecycle.invoke(target, Init.class);
            return new BeanInstance(target, proxies.wrap(target));
        } catch (ReflectiveOperationException e) {
            throw reflectionFailure(bean.name(), e);
        } finally {
            creating.removeLast();
        }
    }

    static RuntimeException reflectionFailure(String source, ReflectiveOperationException error) {
        if (error instanceof InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException runtime) return runtime;
            if (e.getCause() instanceof Error fatal) throw fatal;
        }
        return new IllegalStateException("Cannot invoke " + source, error);
    }

    void close() {
        singletons.destroyAll();
    }
}
