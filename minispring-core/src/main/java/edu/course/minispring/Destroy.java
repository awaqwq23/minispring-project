package edu.course.minispring;

import java.lang.annotation.*;

/**
 * 标记单例 Bean 在容器关闭时执行的销毁回调方法（需为 public 无参 void 实例方法）。
 *
 * <p>仅对已成功初始化的单例目标对象按逆序执行；prototype 对象不由容器自动销毁。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Destroy {}
