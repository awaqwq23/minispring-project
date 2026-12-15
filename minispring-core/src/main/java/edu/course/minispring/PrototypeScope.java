package edu.course.minispring;

import java.util.function.Supplier;

/**
 * 策略模式：原型作用域的具体策略。
 *
 * <p>每次获取都调用 creator 创建新实例，不在容器中缓存。
 */
final class PrototypeScope implements Scope {
    @Override
    public BeanInstance get(String name, Supplier<BeanInstance> creator) {
        return creator.get();
    }
}
