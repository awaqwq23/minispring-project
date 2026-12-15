package edu.course.minispring;

/**
 * Bean 工厂抽象，也是装饰器模式中的 Component 接口。
 */
public interface BeanFactory {
    Object getBean(String name);

    <T> T getBean(Class<T> type);
}
