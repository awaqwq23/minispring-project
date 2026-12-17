package edu.course.minispring;

import java.lang.annotation.*;

/**
 * 标注在构造器参数上，当同类型存在多个候选 Bean 时按注册名称精确限定依赖。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Qualifier {
    String value();
}
