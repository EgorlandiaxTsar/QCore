import com.egorgoncharov.qcore.runtime.EntityReflection;
import com.egorgoncharov.qcore.runtime.connection.AbstractConnectionRegistry;
import com.egorgoncharov.qcore.runtime.connection.ConnectionRegistry;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.EventContext;
import com.egorgoncharov.qcore.runtime.context.EventContextBuilder;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.event.AbstractDeliveryManager;
import com.egorgoncharov.qcore.runtime.event.AbstractOutboundDeliveryDispatcher;
import com.egorgoncharov.qcore.runtime.event.EventModel;
import com.egorgoncharov.qcore.runtime.event.EventType;
import com.egorgoncharov.qcore.runtime.middleware.Middleware;
import io.smallrye.mutiny.Uni;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class AbstractOutboundDeliveryDispatcherTest {
    // Database Entity
    @Getter
    @Setter
    @AllArgsConstructor
    @EqualsAndHashCode
    private static class BookEntity implements Identifiable<UUID> {
        private UUID id;
        private String title;
        private boolean isPublic;
    }

    // REST / Outbound API DTO Projection
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    private static class BookDto implements EntityReflection<BookEntity> {
        private UUID id;
        private String title;

        @Override
        public BookEntity to() {
            return new BookEntity(id, title, false);
        }

        @Override
        public EntityReflection<BookEntity> from(BookEntity entity) {
            return new BookDto(entity.getId(), entity.getTitle());
        }
    }

    @SuperBuilder
    private static class BookContext extends AbstractContext<String> implements EventContextBuilder<BookEntity, UUID, String> {
        @Override
        public EventContext<BookEntity, UUID, String> toEventContext() {
            return null;
        }
    }

    private static class TestRegistry extends AbstractConnectionRegistry<UUID, String> {
    }

    private static class TestDeliveryManager extends AbstractDeliveryManager<BookEntity, UUID, BookContext, String> {
    }

    @Test
    void shouldBucketUsersByVisibilityMaskAndProjectDtoOncePerBucket() throws InterruptedException {
        TestRegistry registry = new TestRegistry();
        TestDeliveryManager manager = new TestDeliveryManager();
        UUID admin1 = UUID.randomUUID();
        UUID admin2 = UUID.randomUUID();
        UUID reader = UUID.randomUUID();
        UUID blockedUser = UUID.randomUUID();
        registry.register(admin1, "ADMIN");
        registry.register(admin2, "ADMIN");
        registry.register(reader, "READER");
        registry.register(blockedUser, "NONE");
        BookEntity publicBook = new BookEntity(UUID.randomUUID(), "Public Book", true);
        BookEntity privateBook = new BookEntity(UUID.randomUUID(), "Private Book", false);
        AtomicInteger dtoProjections = new AtomicInteger(0);
        Map<List<UUID>, EventModel<BookEntity, UUID>> sentBatches = new ConcurrentHashMap<>();
        CountDownLatch sendLatch = new CountDownLatch(2); // Expecting 2 buckets: [admin1, admin2] and [reader]
        AbstractOutboundDeliveryDispatcher<BookEntity, UUID, BookContext, String, BookDto, UUID, String> dispatcher = new AbstractOutboundDeliveryDispatcher<>() {
            @Override
            protected AbstractDeliveryManager<BookEntity, UUID, BookContext, String> deliveryManager() {
                return manager;
            }

            @Override
            protected ConnectionRegistry<UUID, String> connectionRegistry() {
                return registry;
            }

            @Override
            protected Middleware<List<Boolean>, EventContext<BookEntity, UUID, String>, String> viewGuard() {
                return ctx -> {
                    String role = ctx.principal();
                    List<Boolean> perms = ctx.targets().stream().map(book -> switch (role) {
                        case "ADMIN" -> true;               // Mask: [true, true]
                        case "READER" -> book.isPublic();   // Mask: [true, false]
                        default -> false;                   // Mask: [false, false] -> empty, skipped
                    }).toList();
                    return Uni.createFrom().item(perms);
                };
            }

            @Override
            protected BookDto entityReflectionConverter() {
                return new BookDto() {
                    @Override
                    public EntityReflection<BookEntity> from(BookEntity entity) {
                        dtoProjections.incrementAndGet();
                        return super.from(entity);
                    }
                };
            }

            @Override
            public String reconstructPrincipal(UUID principalId, String metadata) {
                return metadata;
            }

            @Override
            public void send(EventModel<BookEntity, UUID> event, List<UUID> receivers) {
                sentBatches.put(List.copyOf(receivers), event);
                sendLatch.countDown();
            }

            @Override
            protected void handleDispatchFailure(Throwable failure, EventContext<BookEntity, UUID, String> context) {
                fail("Unexpected dispatch failure: " + failure.getMessage());
            }
        };
        EventContext<BookEntity, UUID, String> event = EventContext.<BookEntity, UUID, String>builder()
                .event(EventType.UPDATED)
                .targets(List.of(publicBook, privateBook))
                .principal("system")
                .build();
        dispatcher.dispatch(event);
        assertTrue(sendLatch.await(2, TimeUnit.SECONDS), "Timed out waiting for outbound dispatch");

        // 1. Blocked user ([false, false]) is skipped; only 2 distinct buckets are sent
        assertEquals(2, sentBatches.size());

        // 2. Admin1 & Admin2 share one bucket containing both projected DTOs
        EventModel<BookEntity, UUID> adminEvent = sentBatches.entrySet().stream()
                .filter(e -> e.getKey().containsAll(List.of(admin1, admin2)) && e.getKey().size() == 2)
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected combined bucket for admin1 and admin2"));
        assertEquals(2, adminEvent.getTargets().size());

        // 3. Reader receives only the public book projected as BookDto
        EventModel<BookEntity, UUID> readerEvent = sentBatches.get(List.of(reader));
        assertNotNull(readerEvent);
        assertEquals(1, readerEvent.getTargets().size());
        assertEquals("Public Book", ((BookDto) readerEvent.getTargets().getFirst()).getTitle());

        // 4. transformEventContext projected entities once per unique bucket (2 items for Admin + 1 item for Reader = 3)
        assertEquals(3, dtoProjections.get());
    }

    @Test
    void shouldFailClosedOnInvalidViewGuardOutputAndTreatNullsAsFalse() throws InterruptedException {
        TestRegistry registry = new TestRegistry();
        TestDeliveryManager manager = new TestDeliveryManager();
        UUID brokenUser = UUID.randomUUID();
        UUID partialNullUser = UUID.randomUUID();
        registry.register(brokenUser, "BROKEN_GUARD");
        registry.register(partialNullUser, "NULL_ELEMENT_GUARD");
        BookEntity book1 = new BookEntity(UUID.randomUUID(), "Book 1", true);
        BookEntity book2 = new BookEntity(UUID.randomUUID(), "Book 2", true);
        AtomicReference<Throwable> capturedFailure = new AtomicReference<>();
        Map<List<UUID>, EventModel<BookEntity, UUID>> sentBatches = new ConcurrentHashMap<>();
        CountDownLatch sendLatch = new CountDownLatch(1);
        AbstractOutboundDeliveryDispatcher<BookEntity, UUID, BookContext, String, BookDto, UUID, String> dispatcher = new AbstractOutboundDeliveryDispatcher<>() {
            @Override
            protected AbstractDeliveryManager<BookEntity, UUID, BookContext, String> deliveryManager() {
                return manager;
            }

            @Override
            protected ConnectionRegistry<UUID, String> connectionRegistry() {
                return registry;
            }

            @Override
            protected Middleware<List<Boolean>, EventContext<BookEntity, UUID, String>, String> viewGuard() {
                return ctx -> {
                    if ("BROKEN_GUARD".equals(ctx.principal())) {
                        // Mismatched size (1 permission for 2 targets) -> must fail closed!
                        return Uni.createFrom().item(List.of(true));
                    }
                    // Null entry at index 1 must be safely treated as false
                    return Uni.createFrom().item(Arrays.asList(true, null));
                };
            }

            @Override
            protected BookDto entityReflectionConverter() {
                return new BookDto();
            }

            @Override
            public String reconstructPrincipal(UUID principalId, String metadata) {
                return metadata;
            }

            @Override
            public void send(EventModel<BookEntity, UUID> event, List<UUID> receivers) {
                sentBatches.put(List.copyOf(receivers), event);
                sendLatch.countDown();
            }

            @Override
            protected void handleDispatchFailure(Throwable failure, EventContext<BookEntity, UUID, String> context) {
                capturedFailure.set(failure);
            }
        };
        dispatcher.dispatch(EventContext.<BookEntity, UUID, String>builder()
                .event(EventType.CREATED)
                .targets(List.of(book1, book2))
                .principal("system")
                .build());
        assertTrue(sendLatch.await(2, TimeUnit.SECONDS));
        // Broken guard user was isolated and dropped without leaking data or crashing other users
        assertInstanceOf(IllegalStateException.class, capturedFailure.get());
        assertEquals(1, sentBatches.size());
        // Null permission element was safely treated as false (only Book 1 sent)
        EventModel<BookEntity, UUID> partialEvent = sentBatches.get(List.of(partialNullUser));
        assertNotNull(partialEvent);
        assertEquals(1, partialEvent.getTargets().size());
        assertEquals("Book 1", ((BookDto) partialEvent.getTargets().getFirst()).getTitle());
    }
}