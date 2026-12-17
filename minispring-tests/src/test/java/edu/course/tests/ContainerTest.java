package edu.course.tests;

import static edu.course.minispring.ScopeType.*;

import static org.junit.jupiter.api.Assertions.*;

import edu.course.minispring.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class ContainerTest {
    public interface Action {
        void run();

        int calls();
    }

    public static class History {
        final List<String> events = new ArrayList<>();

        @Destroy
        public void close() {
            events.add("history");
        }
    }

    public static class Worker implements Action {
        private final History history;
        private int calls;

        public Worker(History history) {
            this.history = history;
            history.events.add("new");
        }

        @Init
        public void start() {
            history.events.add("init");
        }

        @Destroy
        public void stop() {
            history.events.add("worker");
        }

        @Monitored
        public void run() {
            calls++;
        }

        public int calls() {
            return calls;
        }
    }

    public record Client(Action action) {}

    public record Named(@Qualifier("work") Action action) {}

    public record Missing(@Qualifier("absent") Action action) {}

    public record Wrong(@Qualifier("history") Action action) {}

    public record A(B b) {}

    public record B(A a) {}

    public static class BadConstructor {
        public BadConstructor() {}

        public BadConstructor(History h) {}
    }

    public static class PrivateOnly {
        private PrivateOnly() {}
    }

    public abstract static class AbstractComponent {}

    public static class UnregisteredCollaborator {}

    public record NeedsUnregistered(UnregisteredCollaborator dep) {}

    public static class InvalidInitSignature {
        @Init
        public void start(String unexpected) {}
    }

    public static class NoInterface {
        @Monitored
        public void run() {}
    }

    public static class BrokenDestroy {
        @Destroy
        public void stop() {
            throw new IllegalStateException("cleanup");
        }
    }

    public static class Retry {
        private final History h;

        public Retry(History h) {
            this.h = h;
        }

        @Init
        public void start() {
            h.events.add("attempt");
            if (h.events.size() == 1) throw new IllegalArgumentException("first");
        }
    }

    public static class Failing implements Action {
        static final RuntimeException FAILURE = new IllegalArgumentException("business");
        private int calls;

        @Monitored
        public void run() {
            calls++;
            throw FAILURE;
        }

        public int calls() {
            return calls;
        }
    }

    private final List<String> trace = new ArrayList<>();
    private static final List<String> ORDER =
            List.of("log-enter", "timer-start", "target", "timer-end", "log-exit");

    private MiniApplicationContext configured(ScopeType scope) {
        var ctx = new MiniApplicationContext(trace::add);
        ctx.register("history", History.class, SINGLETON);
        ctx.register("work", Worker.class, scope);
        ctx.register("client", Client.class, SINGLETON);
        return ctx;
    }

    @Test
    void T01_nameAndType() {
        try (var ctx = configured(SINGLETON)) {
            ctx.start();
            assertSame(ctx.getBean("work"), ctx.getBean(Action.class));
        }
    }

    @Test
    void T02_lazySingleton() {
        try (var ctx = configured(SINGLETON)) {
            ctx.start();
            History h = ctx.getBean(History.class);
            assertTrue(h.events.isEmpty());
            assertSame(ctx.getBean("work"), ctx.getBean("work"));
            assertEquals(List.of("new", "init"), h.events);
        }
    }

    @Test
    void T03_prototypesAreNotDestroyed() {
        var ctx = configured(PROTOTYPE);
        ctx.start();
        var h = ctx.getBean(History.class);
        var client = ctx.getBean(Client.class);
        assertSame(client.action(), ctx.getBean(Client.class).action());
        assertNotSame(client.action(), ctx.getBean(Action.class));
        ctx.close();
        assertEquals(List.of("new", "init", "new", "init", "history"), h.events);
    }

    @Test
    void T04_injectSharedDependency() {
        try (var ctx = configured(SINGLETON)) {
            ctx.start();
            assertSame(ctx.getBean(Client.class).action(), ctx.getBean(Action.class));
        }
    }

    @Test
    void T05_ambiguousDependency() {
        try (var ctx = configured(SINGLETON)) {
            ctx.register("other", Worker.class, SINGLETON);
            ctx.start();
            var ex = assertThrows(IllegalStateException.class, () -> ctx.getBean(Client.class));
            assertTrue(ex.getMessage().contains("other"));
        }
    }

    @Test
    void T06_qualifiedDependency() {
        try (var ctx = configured(SINGLETON)) {
            ctx.register("other", Worker.class, SINGLETON);
            ctx.register("named", Named.class, SINGLETON);
            ctx.register("missing", Missing.class, SINGLETON);
            ctx.register("wrong", Wrong.class, SINGLETON);
            ctx.start();
            assertSame(ctx.getBean("work"), ctx.getBean(Named.class).action());
            assertTrue(
                    assertThrows(IllegalStateException.class, () -> ctx.getBean(Missing.class))
                            .getMessage()
                            .contains("absent"));
            assertTrue(
                    assertThrows(IllegalStateException.class, () -> ctx.getBean(Wrong.class))
                            .getMessage()
                            .contains("history"));
        }
    }

    @Test
    void T07_cyclePathResetsAndFailedInitCanRetry() {
        try (var ctx = configured(SINGLETON)) {
            ctx.register("A", A.class, SINGLETON);
            ctx.register("B", B.class, SINGLETON);
            ctx.register("retry", Retry.class, SINGLETON);
            ctx.start();
            for (int i = 0; i < 2; i++) {
                assertTrue(
                        assertThrows(IllegalStateException.class, () -> ctx.getBean("A"))
                                .getMessage()
                                .contains("A -> B -> A"));
            }
            assertThrows(IllegalArgumentException.class, () -> ctx.getBean(Retry.class));
            assertSame(ctx.getBean(Retry.class), ctx.getBean(Retry.class));
            assertEquals(List.of("attempt", "attempt"), ctx.getBean(History.class).events);
        }
    }

    @Test
    void T08_reverseCloseContinuesAfterFailure() {
        var ctx = configured(SINGLETON);
        ctx.register("bad", BrokenDestroy.class, SINGLETON);
        ctx.start();
        ctx.getBean(Client.class);
        var h = ctx.getBean(History.class);
        ctx.getBean("bad");
        assertThrows(IllegalStateException.class, ctx::close);
        ctx.close();
        assertEquals(List.of("new", "init", "worker", "history"), h.events);
    }

    @Test
    void T09_freshChainForEachMonitoredCall() {
        try (var ctx = configured(SINGLETON)) {
            ctx.start();
            var action = ctx.getBean(Action.class);
            for (int i = 1; i <= 2; i++) {
                trace.clear();
                action.run();
                assertEquals(i, action.calls());
                assertEquals(ORDER, trace);
            }
        }
    }

    @Test
    void T10_originalFailureEscapesBothFinallyBlocks() {
        try (var ctx = new MiniApplicationContext(trace::add)) {
            ctx.register("bad", Failing.class, SINGLETON);
            ctx.start();
            Action action = ctx.getBean(Action.class);
            assertSame(Failing.FAILURE, assertThrows(RuntimeException.class, action::run));
            assertEquals(1, action.calls());
            assertEquals(ORDER, trace);
        }
    }

    @Test
    void T11_injectedProxyAndConcreteLookup() {
        try (var ctx = configured(SINGLETON)) {
            ctx.start();
            ctx.getBean(Client.class).action().run();
            assertEquals(ORDER, trace);
            var ex = assertThrows(IllegalStateException.class, () -> ctx.getBean(Worker.class));
            assertTrue(ex.getMessage().contains("Worker"));
        }
    }

    @Test
    void T12_exactlyOneCountPerExternalRequest() {
        try (var ctx = configured(SINGLETON)) {
            ctx.start();
            ctx.getBean("work");
            ctx.getBean(Action.class);
            var snapshot = ctx.getBeanAccessStats();
            assertThrows(IllegalStateException.class, () -> ctx.getBean("missing"));
            assertEquals(new BeanAccessStats(2, 2, 0), snapshot);
            assertEquals(new BeanAccessStats(3, 2, 1), ctx.getBeanAccessStats());
        }
    }

    @Test
    void T13_recursiveInjectionIsInternal() {
        try (var ctx = configured(PROTOTYPE)) {
            ctx.start();
            Client client = ctx.getBean(Client.class);
            assertEquals(new BeanAccessStats(1, 1, 0), ctx.getBeanAccessStats());
            assertSame(client, ctx.getBean(Client.class));
            assertNotSame(client.action(), ctx.getBean(Action.class));
            client.action().run();
            assertEquals(ORDER, trace);
            assertEquals(new BeanAccessStats(3, 3, 0), ctx.getBeanAccessStats());
        }
    }

    @Test
    void extra_registrationAndStateGuards() {
        var ctx = configured(SINGLETON);
        assertThrows(
                IllegalStateException.class, () -> ctx.register("work", History.class, SINGLETON));
        assertThrows(IllegalStateException.class, () -> ctx.getBean("work"));
        ctx.register("multi", BadConstructor.class, SINGLETON);
        ctx.register("plain", NoInterface.class, SINGLETON);
        ctx.start();
        assertThrows(
                IllegalStateException.class, () -> ctx.register("late", History.class, SINGLETON));
        assertThrows(IllegalStateException.class, () -> ctx.getBean("multi"));
        assertThrows(IllegalStateException.class, () -> ctx.getBean("plain"));
        ctx.close();
        assertThrows(IllegalStateException.class, () -> ctx.getBean("work"));
    }

    @Test
    void extra_coreContainerGuards() {
        try (var ctx = new MiniApplicationContext(trace::add)) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ctx.register(" ", History.class, SINGLETON));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ctx.register("iface", Action.class, SINGLETON));
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ctx.register("abs", AbstractComponent.class, SINGLETON));

            ctx.register("privateOnly", PrivateOnly.class, SINGLETON);
            ctx.register("needsMissing", NeedsUnregistered.class, SINGLETON);
            ctx.register("badInit", InvalidInitSignature.class, SINGLETON);
            ctx.start();

            assertThrows(IllegalStateException.class, () -> ctx.getBean("privateOnly"));
            var missing =
                    assertThrows(IllegalStateException.class, () -> ctx.getBean("needsMissing"));
            assertTrue(missing.getMessage().contains("UnregisteredCollaborator"));
            assertThrows(IllegalStateException.class, () -> ctx.getBean("badInit"));
        }
    }
}
