package edu.course.minispring;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

final class ProxyFactory {
    private final Consumer<String> trace;
    private final List<MethodInterceptor> chain;

    ProxyFactory(Consumer<String> trace) {
        this.trace = trace;
        chain = List.of(new LoggingInterceptor(trace), new TimingInterceptor(trace));
    }

    Object wrap(Object target) {
        Class<?> type = target.getClass();
        boolean monitored =
                Arrays.stream(type.getMethods())
                        .anyMatch(m -> m.isAnnotationPresent(Monitored.class));
        if (!monitored) return target;

        Set<Class<?>> interfaces = new LinkedHashSet<>();
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            interfaces.addAll(List.of(c.getInterfaces()));
        }
        if (interfaces.isEmpty())
            throw new IllegalStateException("@Monitored requires an interface: " + type);
        return Proxy.newProxyInstance(
                type.getClassLoader(),
                interfaces.toArray(Class<?>[]::new),
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "equals" -> proxy == args[0];
                            case "hashCode" -> System.identityHashCode(proxy);
                            default -> target.toString();
                        };
                    }
                    var implementation =
                            type.getMethod(method.getName(), method.getParameterTypes());
                    if (!implementation.isAnnotationPresent(Monitored.class)) {
                        return MethodInvocation.call(target, implementation, args);
                    }
                    return new MethodInvocation(chain, target, implementation, args, trace)
                            .proceed();
                });
    }
}
