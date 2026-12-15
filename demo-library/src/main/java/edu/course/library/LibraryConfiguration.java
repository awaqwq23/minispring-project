package edu.course.library;

import edu.course.library.event.AuditListener;
import edu.course.library.event.BorrowEventPublisher;
import edu.course.library.event.NoticeListener;
import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecordStore;
import edu.course.library.notice.EmailNoticeSender;
import edu.course.library.notice.LegacySmsClient;
import edu.course.library.notice.SmsGatewayRecorder;
import edu.course.library.notice.SmsNoticeAdapter;
import edu.course.library.policy.BorrowPolicyRouter;
import edu.course.library.policy.StudentPolicy;
import edu.course.library.policy.TeacherPolicy;
import edu.course.library.workflow.BorrowWorkflow;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

/**
 * 图书模块的装配入口（Composition Root）。
 *
 * <p>在这里选择通知实现：sms=true 时注册 {@link SmsNoticeAdapter} 适配器，
 * 否则注册 {@link EmailNoticeSender}；两者对业务都表现为 {@link edu.course.library.notice.NoticeSender NoticeSender} 目标接口。
 * 观察者名单在 {@link #connectListeners} 中通过发布者注册。
 */
public final class LibraryConfiguration {
    private LibraryConfiguration() {}

    public static void register(MiniApplicationContext ctx, boolean sms) {
        ctx.register("books", BookStore.class, ScopeType.SINGLETON);
        ctx.register("records", BorrowRecordStore.class, ScopeType.SINGLETON);
        ctx.register("publisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        ctx.register("studentPolicy", StudentPolicy.class, ScopeType.SINGLETON);
        ctx.register("teacherPolicy", TeacherPolicy.class, ScopeType.SINGLETON);
        ctx.register("policyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        ctx.register("workflow", BorrowWorkflow.class, ScopeType.SINGLETON);
        ctx.register("library", LibraryService.class, ScopeType.SINGLETON);
        if (sms) {
            ctx.register("smsRecorder", SmsGatewayRecorder.class, ScopeType.SINGLETON);
            ctx.register("smsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            ctx.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
        } else {
            ctx.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
        }
        ctx.register("noticeListener", NoticeListener.class, ScopeType.SINGLETON);
        ctx.register("auditListener", AuditListener.class, ScopeType.SINGLETON);
    }

    /** 观察者模式：向主题注册通知监听者和审计监听者。 */
    public static void connectListeners(MiniApplicationContext ctx) {
        BorrowEventPublisher publisher = ctx.getBean(BorrowEventPublisher.class);
        publisher.addListener(ctx.getBean(NoticeListener.class));
        publisher.addListener(ctx.getBean(AuditListener.class));
    }
}
