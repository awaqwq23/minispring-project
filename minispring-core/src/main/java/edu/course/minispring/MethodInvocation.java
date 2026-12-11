package edu.course.minispring;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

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
