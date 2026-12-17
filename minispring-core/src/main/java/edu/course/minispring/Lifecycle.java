package edu.course.minispring;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * 生命周期回调辅助类：通过反射查找并校验唯一的 {@link Init} 或 {@link Destroy} 方法并执行。
 */
final class Lifecycle {
    static void invoke(Object target, Class<? extends Annotation> annotation) {
        Method callback = null;
        for (Method method : target.getClass().getMethods()) {
            if (!method.isAnnotationPresent(annotation)) continue;
            if (callback != null
                    || method.getParameterCount() != 0
                    || method.getReturnType() != void.class
                    || Modifier.isStatic(method.getModifiers())) {
                throw new IllegalStateException("Expected one public void callback: " + method);
            }
            callback = method;
        }
        if (callback != null) {
            try {
                callback.invoke(target);
            } catch (ReflectiveOperationException e) {
                throw DefaultBeanFactory.reflectionFailure(callback.toString(), e);
            }
        }
    }
}
