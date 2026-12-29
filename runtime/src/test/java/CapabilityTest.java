import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.capability.Capability;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.loader.ContextLoader;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.middleware.MiddlewareChain;
import io.smallrye.mutiny.Uni;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CapabilityTest {
    @Getter
    @SuperBuilder
    private static class SimpleContext extends AbstractContext<String> {
        private final String payload;
    }

    @Test
    void shouldLoadContextRunChainAndReturnSuccessResult() {
        MiddlewareChain<String, SimpleContext, String> chain = new MiddlewareChain<>() {
            @Override
            protected void handleAsyncFailure(Throwable failure, SimpleContext context) {
            }
        };
        chain.yield(context -> Result.ok(context.principal() + ":" + context.getPayload()).toUni()).lock();
        Capability<String, SimpleContext, String, String> capability = new Capability<>() {
            @Override
            public MiddlewareChain<String, SimpleContext, String> middlewareChain() {
                return chain;
            }

            @Override
            public ContextLoader<SimpleContext, String, String> contextLoader() {
                return args -> Result.ok(SimpleContext.builder()
                        .principal("user-1")
                        .payload(args)
                        .build()).toUni();
            }
        };
        Result<String> result = capability.call("hello").await().indefinitely();
        assertTrue(result.success());
        assertEquals("user-1:hello", result.result());
    }

    @Test
    void shouldRecoverQCoreExceptionIntoFailedResult() {
        MiddlewareChain<String, SimpleContext, String> chain = new MiddlewareChain<>() {
            @Override
            protected void handleAsyncFailure(Throwable failure, SimpleContext context) {
            }
        };
        chain.chain(ctx -> Uni.createFrom().failure(new QCoreException(Result.is(null, "Forbidden", 403))));
        chain.yield(ctx -> Result.ok("unreachable").toUni());
        chain.lock();
        Capability<String, SimpleContext, String, String> capability = new Capability<>() {
            @Override
            public MiddlewareChain<String, SimpleContext, String> middlewareChain() {
                return chain;
            }

            @Override
            public ContextLoader<SimpleContext, String, String> contextLoader() {
                return args -> Result.ok(SimpleContext.builder().principal("guest").payload(args).build()).toUni();
            }
        };
        Result<String> result = capability.call("secret").await().indefinitely();
        assertFalse(result.success());
        assertEquals(403, result.code());
    }
}
