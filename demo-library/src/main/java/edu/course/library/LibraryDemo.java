package edu.course.library;

import edu.course.library.event.AuditListener;
import edu.course.library.event.NoticeListener;
import edu.course.library.model.Book;
import edu.course.library.model.BookState;
import edu.course.library.model.BookStore;
import edu.course.library.model.BorrowRecordStore;
import edu.course.library.model.BorrowRequest;
import edu.course.library.model.BorrowerType;
import edu.course.library.notice.EmailNoticeSender;
import edu.course.library.notice.NoticeDeliveryException;
import edu.course.library.notice.NoticeSender;
import edu.course.library.notice.SmsGatewayRecorder;
import edu.course.minispring.MiniApplicationContext;

public final class LibraryDemo {
    private LibraryDemo() {}

    public static void main(String[] args) {
        run(false);
        run(true);
    }

    private static void run(boolean sms) {
        System.out.println("=== Library / " + (sms ? "SMS" : "Email") + " ===");
        try (MiniApplicationContext ctx = new MiniApplicationContext(System.out::println)) {
            LibraryConfiguration.register(ctx, sms);
            ctx.start();
            LibraryConfiguration.connectListeners(ctx);
            BookStore books = ctx.getBean(BookStore.class);
            books.add(new Book("B-001", BookState.AVAILABLE));
            books.add(new Book("B-002", BookState.AVAILABLE));
            books.add(new Book("B-003", BookState.MAINTENANCE));
            LibraryOperations library = ctx.getBean(LibraryOperations.class);
            System.out.println(
                    library.borrow(
                            new BorrowRequest("13800000001", BorrowerType.STUDENT, "B-001")));
            System.out.println(
                    library.borrow(
                            new BorrowRequest("13800000002", BorrowerType.TEACHER, "B-002")));
            for (String id : new String[] {"B-001", "B-003"}) {
                try {
                    library.borrow(new BorrowRequest("reader", BorrowerType.STUDENT, id));
                } catch (IllegalStateException e) {
                    System.out.println("Rejected: " + e.getMessage());
                }
            }
            library.returnBook("B-001");
            System.out.println("Returned B-001: " + books.get("B-001").state());
            System.out.println(
                    library.borrow(
                            new BorrowRequest("13800000001", BorrowerType.STUDENT, "B-001")));
            System.out.println(
                    "records="
                            + ctx.getBean(BorrowRecordStore.class).records().size()
                            + ", notices="
                            + ctx.getBean(NoticeListener.class).receivedCount()
                            + ", audit="
                            + ctx.getBean(AuditListener.class).events().size());
            if (sms) {
                SmsGatewayRecorder recorder = ctx.getBean(SmsGatewayRecorder.class);
                System.out.println("SMS calls: " + recorder.calls());
                recorder.failFor("FAIL");
                try {
                    ctx.getBean(NoticeSender.class).send("FAIL", "failure demonstration");
                } catch (NoticeDeliveryException e) {
                    System.out.println("Expected adapter failure: " + e.getMessage());
                }
            } else {
                System.out.println(
                        "Email notices: " + ctx.getBean(EmailNoticeSender.class).notices());
            }
        }
    }
}
