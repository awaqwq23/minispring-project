package edu.course.minispring;

import java.util.function.Supplier;

/**
 * 策略模式：作用域策略接口。
 *
 * <p>Context 为 {@link DefaultBeanFactory}，它按 {@link ScopeType} 选择具体的
 * {@link SingletonScope} 或 {@link PrototypeScope} 策略，决定 Bean 是否复用。
 */
interface Scope {
    BeanInstance get(String name, Supplier<BeanInstance> creator);
}
