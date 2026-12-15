package edu.course.minispring;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 代理模式：为需要监控的 Bean 创建 JDK 动态代理。
 *
 * <p>接口就是 Subject，真实 Bean 是 RealSubject，{@link MonitoredInvocationHandler}
 * 是 InvocationHandler。代理对象与真实对象实现同一接口，调用方无需知道代理存在。
 */
final class ProxyFactory {
    private final Consumer<String> trace;
    private final List<MethodInterceptor> chain;

    ProxyFactory(Consumer<String> trace) {
        this.trace = trace;
        // 责任链：日志在外层、耗时在内层，二者都实现 MethodInterceptor。
        chain = List.of(new LoggingInterceptor(trace), new TimingInterceptor(trace));
    }

    Object wrap(Object target) {
        Class<?> type = target.getClass();
        if (!hasMonitoredMethod(type)) return target;

        Class<?>[] interfaces = interfacesOf(type);
        if (interfaces.length == 0)
            throw new IllegalStateException("@Monitored requires an interface: " + type);
        return Proxy.newProxyInstance(
                type.getClassLoader(),
                interfaces,
                new MonitoredInvocationHandler(target, chain, trace));
    }

    private static boolean hasMonitoredMethod(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (method.isAnnotationPresent(Monitored.class)) return true;
        }
        return false;
    }

    private static Class<?>[] interfacesOf(Class<?> type) {
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            interfaces.addAll(List.of(current.getInterfaces()));
        }
        return interfaces.toArray(Class<?>[]::new);
    }
}
