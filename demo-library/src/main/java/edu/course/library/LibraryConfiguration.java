package edu.course.library;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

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

    public static void connectListeners(MiniApplicationContext ctx) {
        BorrowEventPublisher publisher = ctx.getBean(BorrowEventPublisher.class);
        publisher.addListener(ctx.getBean(NoticeListener.class));
        publisher.addListener(ctx.getBean(AuditListener.class));
    }
}
