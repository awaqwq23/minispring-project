package edu.course.minispring;

import java.util.function.Supplier;

interface Scope {
    Object get(String name, Supplier<BeanInstance> creator);
}
