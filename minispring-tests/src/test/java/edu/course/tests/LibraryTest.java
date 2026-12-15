package edu.course.tests;

import static org.junit.jupiter.api.Assertions.*;

import edu.course.library.*;
import edu.course.library.event.*;
import edu.course.library.model.*;
import edu.course.library.notice.*;
import edu.course.library.policy.*;
import edu.course.library.workflow.*;
import edu.course.minispring.MiniApplicationContext;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class LibraryTest {
    // Business unit fixture deliberately constructs collaborators without the container.
    private static class Fixture {
        final BookStore books = new BookStore();
        final BorrowRecordStore records = new BorrowRecordStore();
        final BorrowEventPublisher publisher = new BorrowEventPublisher();
        final EmailNoticeSender email = new EmailNoticeSender();
        final NoticeListener notice = new NoticeListener(email);
        final AuditListener audit = new AuditListener();
        final LibraryOperations library =
                new LibraryService(
                        new BorrowWorkflow(
                                books,
                                records,
                                publisher,
                                new BorrowPolicyRouter(new StudentPolicy(), new TeacherPolicy())),
                        books);

        Fixture() {
            books.add(new Book("student", BookState.AVAILABLE));
            books.add(new Book("teacher", BookState.AVAILABLE));
            books.add(new Book("repair", BookState.MAINTENANCE));
            publisher.addListener(notice);
            publisher.addListener(audit);
        }

        BorrowRecord borrow(String id, BorrowerType type) {
            return library.borrow(new BorrowRequest("reader", type, id));
        }
    }

    @Test
    void T15_L01_L02_studentAndTeacherUseDifferentPolicies() {
        Fixture f = new Fixture();
        assertEquals(
                new BorrowRecord("reader", "student", 14),
                f.borrow("student", BorrowerType.STUDENT));
        assertEquals(BookState.BORROWED, f.books.get("student").state());
        assertEquals(1, f.records.records().size());
        assertEquals(1, f.notice.receivedCount());
        assertEquals(1, f.audit.events().size());
        assertEquals(
                new BorrowRecord("reader", "teacher", 30),
                f.borrow("teacher", BorrowerType.TEACHER));
        assertEquals(BookState.BORROWED, f.books.get("teacher").state());
        assertEquals(2, f.records.records().size());
        assertEquals(2, f.notice.receivedCount());
        assertEquals(2, f.audit.events().size());
    }

    @Test
    void T15_T16_L03_L04_rejectionsHaveNoSuccessfulSideEffects() {
        Fixture f = new Fixture();
        f.borrow("student", BorrowerType.STUDENT);
        List<BorrowRecord> before = f.records.records();
        assertThrows(IllegalStateException.class, () -> f.borrow("student", BorrowerType.TEACHER));
        assertThrows(IllegalStateException.class, () -> f.borrow("repair", BorrowerType.STUDENT));
        assertEquals(BookState.BORROWED, f.books.get("student").state());
        assertEquals(BookState.MAINTENANCE, f.books.get("repair").state());
        assertEquals(before, f.records.records());
        assertEquals(1, f.publisher.publishedCount());
        assertEquals(1, f.notice.receivedCount());
        assertEquals(1, f.audit.events().size());
        assertEquals(
                List.of(new Notice("reader", "Borrowed student for 14 days")), f.email.notices());
        assertEquals(new BorrowSucceededEvent(before.getFirst()), f.audit.events().getFirst());
    }

    @Test
    void T15_L05_onlyBorrowedBooksCanBeReturnedAndBorrowedAgain() {
        Fixture f = new Fixture();
        assertThrows(IllegalStateException.class, () -> f.library.returnBook("student"));
        assertThrows(IllegalStateException.class, () -> f.library.returnBook("repair"));
        assertEquals(BookState.AVAILABLE, f.books.get("student").state());
        assertEquals(BookState.MAINTENANCE, f.books.get("repair").state());
        f.borrow("student", BorrowerType.STUDENT);
        f.library.returnBook("student");
        assertEquals(BookState.AVAILABLE, f.books.get("student").state());
        assertEquals(1, f.records.records().size());
        assertEquals(1, f.publisher.publishedCount());
        assertEquals(14, f.borrow("student", BorrowerType.STUDENT).days());
        assertEquals(2, f.records.records().size());
    }

    @Test
    void T17_L08_smsAdapterMapsSuccessAndFalseWithoutChangingLegacyApi() {
        SmsGatewayRecorder recorder = new SmsGatewayRecorder();
        NoticeSender sender = new SmsNoticeAdapter(new LegacySmsClient(recorder));
        sender.send("13800000001", "hello");
        recorder.failFor("13800000002");
        NoticeDeliveryException error =
                assertThrows(
                        NoticeDeliveryException.class, () -> sender.send("13800000002", "failure"));
        assertTrue(error.getMessage().contains("13800000002"));
        assertEquals(
                List.of(new Notice("13800000001", "hello"), new Notice("13800000002", "failure")),
                recorder.calls());
    }

    @Test
    void T18_L06_L07_realContainerSupportsBothNotificationChannelsAndAop() {
        for (boolean sms : new boolean[] {false, true}) {
            List<String> trace = new ArrayList<>();
            try (MiniApplicationContext ctx = new MiniApplicationContext(trace::add)) {
                LibraryConfiguration.register(ctx, sms);
                ctx.start();
                LibraryConfiguration.connectListeners(ctx);
                BookStore books = ctx.getBean(BookStore.class);
                books.add(new Book("B-1", BookState.AVAILABLE));
                LibraryOperations library = ctx.getBean(LibraryOperations.class);
                assertSame(library, ctx.getBean(LibraryOperations.class));
                trace.clear();
                BorrowRecord record =
                        library.borrow(
                                new BorrowRequest("13800000001", BorrowerType.STUDENT, "B-1"));
                assertEquals(14, record.days());
                assertEquals(
                        List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                        trace);
                assertEquals(BookState.BORROWED, books.get("B-1").state());
                assertEquals(List.of(record), ctx.getBean(BorrowRecordStore.class).records());
                assertEquals(1, ctx.getBean(BorrowEventPublisher.class).publishedCount());
                assertEquals(1, ctx.getBean(NoticeListener.class).receivedCount());
                assertEquals(
                        List.of(new BorrowSucceededEvent(record)),
                        ctx.getBean(AuditListener.class).events());
                List<Notice> expected =
                        List.of(new Notice("13800000001", "Borrowed B-1 for 14 days"));
                if (sms) assertEquals(expected, ctx.getBean(SmsGatewayRecorder.class).calls());
                else assertEquals(expected, ctx.getBean(EmailNoticeSender.class).notices());
            }
        }
    }
}
