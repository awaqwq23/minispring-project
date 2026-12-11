package edu.course.minispring;

import java.util.function.Supplier;

final class PrototypeScope implements Scope {
    public Object get(String name, Supplier<BeanInstance> creator) {
        return creator.get().exposed();
    }
}
