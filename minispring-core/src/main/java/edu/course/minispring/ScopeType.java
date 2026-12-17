package edu.course.minispring;

/**
 * Bean 作用域类型，用于在 {@link DefaultBeanFactory} 中选择对应的 {@link Scope} 策略。
 */
public enum ScopeType {
    SINGLETON,
    PROTOTYPE
}
