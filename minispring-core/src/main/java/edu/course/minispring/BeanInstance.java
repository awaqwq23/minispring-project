package edu.course.minispring;

/**
 * 已创建的 Bean 实例对：同时保存原始目标对象 {@code target} 与对外暴露对象 {@code exposed}。
 *
 * <p>当 Bean 需要 AOP 监控增强时，{@code exposed} 为 JDK 动态代理，{@code target}
 * 为真实实现对象；容器关闭时必须对 {@code target} 执行 {@link Destroy} 回调，不能与代理混淆。
 */
record BeanInstance(Object target, Object exposed) {}
