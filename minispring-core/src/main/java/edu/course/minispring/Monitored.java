package edu.course.minispring;

import java.lang.annotation.*;

/**
 * 标记需要由代理统一拦截的方法。
 *
 * <p>代理模式中的增强判定点：只有实现类上标注本注解的方法才会进入拦截器链。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Monitored {}
