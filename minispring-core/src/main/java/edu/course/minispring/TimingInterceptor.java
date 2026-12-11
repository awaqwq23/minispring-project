package edu.course.minispring;

import java.util.function.Consumer;

record TimingInterceptor(Consumer<String> trace) implements MethodInterceptor {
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
