package edu.course.minispring;

import java.lang.annotation.*;

/**
 * 标记 Bean 实例化并完成构造器依赖注入后的初始化回调方法（需为 public 无参 void 实例方法）。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Init {}
