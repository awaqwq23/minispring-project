package edu.course.minispring;

/**
 * Bean 元数据定义：只记录名称、实现类与作用域，不负责直接创建对象。
 *
 * <p>显式注册和未来可选的自动扫描都把类信息封装为本记录后交给
 * {@link BeanDefinitionRegistry}，从而把“发现/登记”与“创建/管理”解耦。
 */
record BeanDefinition(String name, Class<?> type, ScopeType scope) {}
