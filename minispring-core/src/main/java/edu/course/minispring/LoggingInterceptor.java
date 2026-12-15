package edu.course.minispring;

import java.util.function.Consumer;

/**
 * 责任链模式：记录进入/退出日志的具体处理者。
 */
record LoggingInterceptor(Consumer<String> trace) implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        trace.accept("log-enter");
        try {
            return invocation.proceed();
        } finally {
            trace.accept("log-exit");
        }
    }
}
