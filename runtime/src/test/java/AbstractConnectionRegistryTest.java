import com.egorgoncharov.qcore.runtime.connection.AbstractConnectionRegistry;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class AbstractConnectionRegistryTest {
    private static class TestRegistry extends AbstractConnectionRegistry<UUID, String> {
    }

    @Test
    void shouldTrackReferenceCountsAcrossMultipleRegistrations() {
        TestRegistry registry = new TestRegistry();
        UUID userId = UUID.randomUUID();
        registry.register(userId, "USER");
        registry.register(userId, "USER");
        assertEquals("USER", registry.get(userId).orElseThrow());
        registry.unregister(userId);
        assertTrue(registry.get(userId).isPresent(), "User should remain registered while 1 session is active");
        registry.unregister(userId);
        assertTrue(registry.get(userId).isEmpty(), "User should be removed once all sessions close");
    }

    @Test
    void shouldPreserveReferenceCountOnUpdateAndReplaceAll() {
        TestRegistry registry = new TestRegistry();
        UUID userA = UUID.randomUUID();
        UUID userB = UUID.randomUUID();
        registry.register(userA, "USER");
        registry.register(userA, "USER");
        registry.register(userB, "USER");
        registry.update(userA, "MODERATOR");
        registry.replaceAll((id, role) -> role + "_VERIFIED");
        assertEquals("MODERATOR_VERIFIED", registry.get(userA).orElseThrow());
        assertEquals("USER_VERIFIED", registry.get(userB).orElseThrow());
        registry.unregister(userA);
        assertTrue(registry.get(userA).isPresent());
        registry.unregister(userA);
        assertTrue(registry.get(userA).isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableSnapshot() {
        TestRegistry registry = new TestRegistry();
        UUID userId = UUID.randomUUID();
        registry.register(userId, "ADMIN");
        Map<UUID, String> snapshot = registry.snapshot();
        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.put(UUID.randomUUID(), "HACKER"));
    }

    @Test
    void shouldHandleConcurrentRegistrationsAndUnregistrationsSafely() {
        TestRegistry registry = new TestRegistry();
        UUID userId = UUID.randomUUID();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 50).forEach(i -> executor.submit(() -> registry.register(userId, "USER")));
        }
        assertTrue(registry.get(userId).isPresent());
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 49).forEach(i -> executor.submit(() -> registry.unregister(userId)));
        }
        assertTrue(registry.get(userId).isPresent());
        registry.unregister(userId);
        assertTrue(registry.get(userId).isEmpty());
    }
}
