package edu.course.venue;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

/**
 * 场地登记演示入口，也是对象装配点（Composition Root）。
 *
 * <p>显式注册两个通知策略：campusNotice 与 emailNotice。emailNotice 使用装饰器
 * {@link CountingNoticeSender} 包装原始邮件策略 emailSender，因此 VenueService 通过
 * {@code @Qualifier("emailNotice")} 注入的是带计数能力的邮件发送器；通过
 * {@link VenueOperations} 获取的是经过代理增强的对象，而不会拿到实现类本身。
 */
public final class VenueDemo {
    private VenueDemo() {}

    public static void registerBeans(MiniApplicationContext context) {
        context.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
        context.register("campusNotice", CampusNoticeSender.class, ScopeType.SINGLETON);
        context.register("emailSender", EmailNoticeSender.class, ScopeType.SINGLETON);
        // 装饰器模式：emailNotice 包装 emailSender，业务仍面向 NoticeSender 接口。
        context.register("emailNotice", CountingNoticeSender.class, ScopeType.SINGLETON);
        context.register("venueService", VenueService.class, ScopeType.SINGLETON);
    }

    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext(System.out::println)) {
            registerBeans(context);
            context.start();
            VenueOperations venue = context.getBean(VenueOperations.class);
            System.out.println(venue.reserve("A-801", "教学楼 201", "小林"));
            System.out.println("登记总数: " + venue.getRegisteredCount());
            EmailNoticeSender email = context.getBean(EmailNoticeSender.class);
            email.getNotices()
                    .forEach(
                            notice ->
                                    System.out.println(
                                            "模拟邮件 -> "
                                                    + notice.recipient()
                                                    + ": "
                                                    + notice.message()));
        }
    }
}
