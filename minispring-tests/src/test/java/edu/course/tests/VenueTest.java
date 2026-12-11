package edu.course.tests;

import static org.junit.jupiter.api.Assertions.*;

import edu.course.minispring.MiniApplicationContext;
import edu.course.venue.CampusNoticeSender;
import edu.course.venue.EmailNoticeSender;
import edu.course.venue.VenueDemo;
import edu.course.venue.VenueOperations;
import edu.course.venue.VenueStore;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

class VenueTest {
    @Test
    void T14_V01_V02_registrationUsesQualifiedNoticeAndSingletonProxy() {
        List<String> trace = new ArrayList<>();
        try (MiniApplicationContext context = new MiniApplicationContext(trace::add)) {
            VenueDemo.registerBeans(context);
            context.start();
            VenueOperations first = context.getBean(VenueOperations.class);
            VenueOperations second = context.getBean(VenueOperations.class);
            assertSame(first, second, "V02: singleton returns the same exposed proxy");
            assertTrue(Proxy.isProxyClass(first.getClass()));
            VenueStore store = context.getBean(VenueStore.class);
            EmailNoticeSender email = context.getBean(EmailNoticeSender.class);
            CampusNoticeSender campus = context.getBean(CampusNoticeSender.class);
            int before = first.getRegisteredCount();
            trace.clear();

            String receipt = first.reserve("A-801", "教学楼 201", "小林");

            assertEquals("场地已登记:A-801:教学楼 201", receipt);
            assertEquals(
                    List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"), trace);
            assertEquals(before + 1, first.getRegisteredCount());
            assertEquals(List.of("A-801:教学楼 201"), store.getRecords());
            assertEquals(List.of(new EmailNoticeSender.Notice("小林", receipt)), email.getNotices());
            assertTrue(campus.getNotices().isEmpty(), "Qualifier selects emailNotice");
        }
    }
}
