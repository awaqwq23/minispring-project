package edu.course.minispring;

import java.util.function.Consumer;

record LoggingInterceptor(Consumer<String> trace) implements MethodInterceptor {
    public Object invoke(MethodInvocation invocation) throws Throwable {
        trace.accept("log-enter");
        try {
            return invocation.proceed();
        } finally {
            trace.accept("log-exit");
        }
    }
}
