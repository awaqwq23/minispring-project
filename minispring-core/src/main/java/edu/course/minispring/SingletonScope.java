package edu.course.minispring;

import java.util.LinkedHashMap;
import java.util.function.Supplier;

final class SingletonScope implements Scope {
    private final LinkedHashMap<String, BeanInstance> cache = new LinkedHashMap<>();

    public Object get(String name, Supplier<BeanInstance> creator) {
        BeanInstance instance = cache.get(name);
        if (instance == null) {
            // A nested creation may insert other names before its parent completes.
            instance = creator.get();
            cache.put(name, instance);
        }
        return instance.exposed();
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
