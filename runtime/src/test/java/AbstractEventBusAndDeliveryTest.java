import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.EventContext;
import com.egorgoncharov.qcore.runtime.context.EventContextBuilder;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.event.AbstractDeliveryDispatcher;
import com.egorgoncharov.qcore.runtime.event.AbstractDeliveryManager;
import com.egorgoncharov.qcore.runtime.event.AbstractEventBus;
import com.egorgoncharov.qcore.runtime.event.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbstractEventBusAndDeliveryTest {
    @Getter
    @Setter
    @AllArgsConstructor
    private static class DummyEntity implements Identifiable<UUID> {
        private UUID id;
        private String title;
    }

    @SuperBuilder
    private static class DummyContext extends AbstractContext<String> implements EventContextBuilder<DummyEntity, UUID, String> {
        private final DummyEntity entity;

        @Override
        public EventContext<DummyEntity, UUID, String> toEventContext() {
            return EventContext.<DummyEntity, UUID, String>builder()
                    .event(EventType.CREATED)
                    .targets(List.of(entity))
                    .principal(principal())
                    .build();
        }
    }

    private static class TestEventBus extends AbstractEventBus<DummyEntity, UUID, DummyContext, String> {
    }

    private static class TestDeliveryManager extends AbstractDeliveryManager<DummyEntity, UUID, DummyContext, String> {
    }

    private abstract static class TestDeliveryDispatcher extends AbstractDeliveryDispatcher<DummyEntity, UUID, DummyContext, String> {
        public void __start() {
            start(); // Protected `start()` gateway
        }
    }

    @Test
    void shouldRouteEventsFromBusThroughManagerToRegisteredDispatchers() {
        TestEventBus bus = new TestEventBus();
        TestDeliveryManager manager = new TestDeliveryManager();
        List<EventContext<DummyEntity, UUID, String>> received = new ArrayList<>();
        TestDeliveryDispatcher dispatcher = new TestDeliveryDispatcher() {
            @Override
            protected AbstractDeliveryManager<DummyEntity, UUID, DummyContext, String> deliveryManager() {
                return manager;
            }

            @Override
            public void dispatch(EventContext<DummyEntity, UUID, String> context) {
                received.add(context);
            }
        };
        UUID sourceId = manager.registerSource(bus);
        dispatcher.__start();
        DummyEntity book = new DummyEntity(UUID.randomUUID(), "Clean Architecture");
        DummyContext context = DummyContext.builder().principal("author-1").entity(book).build();
        bus.process(context).await().indefinitely();
        assertEquals(1, received.size());
        assertEquals(EventType.CREATED, received.getFirst().getEvent());
        assertEquals(book, received.getFirst().targets().getFirst());
        manager.removeSource(sourceId);
        bus.process(context).await().indefinitely();
        assertEquals(1, received.size());
    }

    @Test
    void shouldDropEventsWhenNoSubscriberIsAttached() {
        TestEventBus bus = new TestEventBus();
        DummyEntity book = new DummyEntity(UUID.randomUUID(), "Orphan Event");
        DummyContext context = DummyContext.builder().principal("author-1").entity(book).build();
        bus.process(context).await().indefinitely();
        List<EventContext<DummyEntity, UUID, String>> lateReceived = new ArrayList<>();
        bus.stream().subscribe().with(lateReceived::add);
        assertTrue(lateReceived.isEmpty());
    }
}
