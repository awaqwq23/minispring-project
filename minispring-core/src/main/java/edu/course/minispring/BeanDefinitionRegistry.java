package edu.course.minispring;

import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bean 定义注册表：保存容器认识的所有 {@link BeanDefinition}，并提供按名称和按类型查找。
 *
 * <p>当前由 {@link MiniApplicationContext#register} 显式写入定义；若后续扩展
 * {@code @Component} 目录扫描，扫描器也只需复用本注册表登记定义，无需改动
 * {@link DefaultBeanFactory} 的创建与依赖装配流程。
 */
final class BeanDefinitionRegistry {
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    void register(BeanDefinition bean) {
        if (bean.name() == null || bean.name().isBlank())
            throw new IllegalArgumentException("Blank bean name");
        if (Modifier.isAbstract(bean.type().getModifiers()) || bean.type().isInterface()) {
            throw new IllegalArgumentException("Expected concrete bean: " + bean.type());
        }
        if (definitions.putIfAbsent(bean.name(), bean) != null) {
            throw new IllegalStateException("Duplicate bean: " + bean.name());
        }
    }

    BeanDefinition named(String name) {
        BeanDefinition bean = definitions.get(name);
        if (bean == null) throw new IllegalStateException("Missing bean: " + name);
        return bean;
    }

    BeanDefinition select(Class<?> type, Qualifier qualifier) {
        if (qualifier != null) {
            BeanDefinition bean = named(qualifier.value());
            if (!type.isAssignableFrom(bean.type())) {
                throw new IllegalStateException(
                        bean.name() + " is not assignable to " + type.getName());
            }
            return bean;
        }
        var matches =
                definitions.values().stream().filter(b -> type.isAssignableFrom(b.type())).toList();
        if (matches.isEmpty())
            throw new IllegalStateException("Missing bean for " + type.getName());
        if (matches.size() > 1) {
            throw new IllegalStateException(
                    "Ambiguous "
                            + type
                            + ": "
                            + matches.stream().map(BeanDefinition::name).toList());
        }
        return matches.getFirst();
    }

    void clear() {
        definitions.clear();
    }
}
