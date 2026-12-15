package edu.course.minispring;

import java.util.function.Consumer;

/**
 * 责任链模式：记录方法耗时的具体处理者。
 */
record TimingInterceptor(Consumer<String> trace) implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        trace.accept("timer-start");
        long start = System.nanoTime();
        try {
            return invocation.proceed();
        } finally {
            long elapsed = System.nanoTime() - start;
            trace.accept("timer-end");
            System.out.printf("%s: %d ns%n", invocation.name(), elapsed);
        }
    }
}
