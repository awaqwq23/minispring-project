package edu.course.minispring;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

/**
 * 责任链模式：一次方法调用的上下文与推进器。
 *
 * <p>持有有序的 {@link MethodInterceptor} 链和当前游标 index。{@link #proceed()}
 * 把请求交给下一个处理者，链末尾才真正调用 target 方法；每次调用都新建本对象，
 * 避免多次调用共享游标。
 */
final class MethodInvocation {
    private final List<MethodInterceptor> chain;
    private final Object target;
    private final Method method;
    private final Object[] args;
    private final Consumer<String> trace;
    private int index;

    MethodInvocation(
            List<MethodInterceptor> chain,
            Object target,
            Method method,
            Object[] args,
            Consumer<String> trace) {
        this.chain = chain;
        this.target = target;
        this.method = method;
        this.args = args;
        this.trace = trace;
    }

    Object proceed() throws Throwable {
        // 责任链推进：交给下一个拦截器；链走完后到达链尾的真实对象。
        if (index < chain.size()) return chain.get(index++).invoke(this);
        trace.accept("target");
        return call(target, method, args);
    }

    static Object call(Object target, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    String name() {
        return method.getName();
    }
}
