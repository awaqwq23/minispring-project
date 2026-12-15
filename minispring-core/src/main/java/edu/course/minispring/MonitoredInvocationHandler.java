package edu.course.minispring;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

/**
 * 代理模式：JDK 动态代理的调用处理器（InvocationHandler）。
 *
 * <p>角色对应：Subject = 业务接口（例如 VenueOperations），RealSubject = 业务实现类，
 * 本类负责接住代理上的接口调用并委托给真实对象 target。只有实现类方法上标注了
 * {@link Monitored} 的调用才会进入拦截器责任链；未标注的方法直接透传。
 */
final class MonitoredInvocationHandler implements InvocationHandler {
    private final Object target;
    private final Class<?> targetType;
    private final List<MethodInterceptor> chain;
    private final Consumer<String> trace;

    MonitoredInvocationHandler(
            Object target, List<MethodInterceptor> chain, Consumer<String> trace) {
        this.target = target;
        this.targetType = target.getClass();
        this.chain = chain;
        this.trace = trace;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return switch (method.getName()) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                default -> target.toString();
            };
        }

        // 接口方法可能声明在接口上，注解则写在实现类方法上，因此先回到实现类查找。
        Method implementation =
                targetType.getMethod(method.getName(), method.getParameterTypes());
        if (!implementation.isAnnotationPresent(Monitored.class)) {
            return MethodInvocation.call(target, implementation, args);
        }

        // 每次调用创建新的 MethodInvocation，作为责任链上下文保存本次调用的推进游标。
        return new MethodInvocation(chain, target, implementation, args, trace).proceed();
    }
}
