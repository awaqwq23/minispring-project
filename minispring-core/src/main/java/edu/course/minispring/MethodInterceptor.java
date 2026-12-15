package edu.course.minispring;

/**
 * 责任链模式：拦截器（Handler）接口。
 *
 * <p>具体处理者包括 {@link LoggingInterceptor} 和 {@link TimingInterceptor}，
 * 由 {@link MethodInvocation#proceed()} 按链上的顺序依次调用。
 */
interface MethodInterceptor {
    Object invoke(MethodInvocation invocation) throws Throwable;
}
