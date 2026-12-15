package edu.course.venue;

import edu.course.minispring.Monitored;
import edu.course.minispring.Qualifier;

/**
 * 场地登记业务实现。
 *
 * <p>角色：代理模式中的 RealSubject；同时也是策略模式的 Context，
 * 通过构造器注入的 {@link NoticeSender} 策略发送通知，{@code @Qualifier} 在装配时选择
 * 经过装饰器增强的邮件策略。
 */
public final class VenueService implements VenueOperations {
    private final VenueStore store;
    private final NoticeSender noticeSender;

    public VenueService(VenueStore store, @Qualifier("emailNotice") NoticeSender noticeSender) {
        this.store = store;
        this.noticeSender = noticeSender;
    }

    // 代理模式：仅该方法标注 @Monitored，外部通过接口调用时进入拦截器责任链。
    @Override
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        String record = activityId + ":" + room;
        store.save(record);
        String receipt = "场地已登记:" + record;
        noticeSender.send(leader, receipt);
        return receipt;
    }

    // 查询方法不加 @Monitored，代理直接透传，不产生日志和耗时记录。
    @Override
    public int getRegisteredCount() {
        return store.count();
    }
}
