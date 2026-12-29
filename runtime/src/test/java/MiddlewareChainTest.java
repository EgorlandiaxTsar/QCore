import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.middleware.ConsumerMiddleware;
import com.egorgoncharov.qcore.runtime.middleware.MiddlewareChain;
import io.smallrye.mutiny.Uni;
import lombok.experimental.SuperBuilder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MiddlewareChainTest {
    @SuperBuilder
    private static class TestContext extends AbstractContext<String> {
    }

    private static class TestChain<R> extends MiddlewareChain<R, TestContext, String> {
        final AtomicReference<Throwable> asyncFailure = new AtomicReference<>();

        @Override
        protected void handleAsyncFailure(Throwable failure, TestContext context) {
            asyncFailure.set(failure);
        }
    }

    @Test
    void shouldExecutePreYieldAndAsyncPostInOrder() throws InterruptedException {
        List<String> trace = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch postLatch = new CountDownLatch(2);
        TestChain<String> chain = new TestChain<>();
        chain
                .chain((ConsumerMiddleware<TestContext, String>) context -> {
                    trace.add("pre1:" + context.principal());
                    return Uni.createFrom().voidItem();
                })
                .chain((ConsumerMiddleware<TestContext, String>) context -> {
                    trace.add("pre2");
                    return Uni.createFrom().voidItem();
                })
                .yield(context -> {
                    trace.add("yield");
                    return Result.ok("created-book").toUni();
                })
                .chain((ConsumerMiddleware<TestContext, String>) context -> {
                    trace.add("post1");
                    postLatch.countDown();
                    return Uni.createFrom().voidItem();
                })
                .chain((ConsumerMiddleware<TestContext, String>) context -> {
                    trace.add("post2");
                    postLatch.countDown();
                    return Uni.createFrom().voidItem();
                })
                .lock();
        Result<String> result = chain.execute(TestContext.builder().principal("alice").build()).await().indefinitely();
        assertTrue(postLatch.await(2, TimeUnit.SECONDS), "Post middleware did not execute in time");
        assertTrue(result.success());
        assertEquals("created-book", result.result());
        assertEquals(List.of("pre1:alice", "pre2", "yield", "post1", "post2"), trace);
        assertNull(chain.asyncFailure.get());
    }

    @Test
    void shouldShortCircuitOnPreMiddlewareFailureAndSkipYieldAndPost() {
        List<String> trace = Collections.synchronizedList(new ArrayList<>());
        TestChain<String> chain = new TestChain<>();
        chain
                .chain(context -> {
                    trace.add("pre1-fail");
                    return Uni.createFrom().failure(new QCoreException(Result.is(null, 403)));
                })
                .yield(context -> {
                    trace.add("yield");
                    return Result.ok("should-not-run").toUni();
                })
                .chain((ConsumerMiddleware<TestContext, String>) context -> {
                    trace.add("post1");
                    return Uni.createFrom().voidItem();
                })
                .lock();
        assertThrows(QCoreException.class, () -> chain.execute(TestContext.builder().principal("bob").build()).await().indefinitely());
        assertEquals(List.of("pre1-fail"), trace);
    }

    @Test
    void shouldSkipPostMiddlewaresWhenYieldReturnsFailureResult() throws InterruptedException {
        List<String> trace = Collections.synchronizedList(new ArrayList<>());
        TestChain<String> chain = new TestChain<>();
        chain
                .yield(context -> {
                    trace.add("yield-bad-request");
                    return Result.<String>is(null, "Invalid input", 403).toUni();
                })
                .chain((ConsumerMiddleware<TestContext, String>) context -> {
                    trace.add("post-should-not-run");
                    return Uni.createFrom().voidItem();
                })
                .lock();
        Result<String> result = chain.execute(TestContext.builder().principal("alice").build()).await().indefinitely();
        Thread.sleep(100); // Brief pause to ensure async executor does not run post
        assertFalse(result.success());
        assertEquals(List.of("yield-bad-request"), trace);
    }

    @Test
    void shouldEnforceLockLifecycleRules() {
        TestChain<String> chain = new TestChain<>();
        TestContext ctx = TestContext.builder().principal("alice").build();
        assertThrows(UnsupportedOperationException.class, () -> chain.execute(ctx));
        chain.lock();
        assertThrows(UnsupportedOperationException.class, () -> chain.chain((ConsumerMiddleware<TestContext, String>) c -> Uni.createFrom().voidItem()));
        assertThrows(UnsupportedOperationException.class, () -> chain.yield(c -> Result.ok("x").toUni()));
    }
}
