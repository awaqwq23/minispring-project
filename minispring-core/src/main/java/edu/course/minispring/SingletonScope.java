package edu.course.minispring;

import java.util.LinkedHashMap;
import java.util.function.Supplier;

/**
 * 策略模式：单例作用域的具体策略。
 *
 * <p>按 Bean 名称缓存同一个 {@link BeanInstance}，关闭容器时按创建逆序销毁原始对象。
 */
final class SingletonScope implements Scope {
    private final LinkedHashMap<String, BeanInstance> cache = new LinkedHashMap<>();

    @Override
    public BeanInstance get(String name, Supplier<BeanInstance> creator) {
        BeanInstance instance = cache.get(name);
        if (instance == null) {
            // 创建当前 Bean 时可能递归创建其他 Bean 并先写入缓存，因此完成后才缓存当前实例。
            instance = creator.get();
            cache.put(name, instance);
        }
        return instance;
    }

    void destroyAll() {
        var failures = new IllegalStateException("Singleton destruction failed");
        while (!cache.isEmpty()) {
            var entry = cache.pollLastEntry();
            try {
                Lifecycle.invoke(entry.getValue().target(), Destroy.class);
            } catch (Throwable cause) {
                failures.addSuppressed(new IllegalStateException(entry.getKey(), cause));
            }
        }
        if (failures.getSuppressed().length > 0) throw failures;
    }
}
