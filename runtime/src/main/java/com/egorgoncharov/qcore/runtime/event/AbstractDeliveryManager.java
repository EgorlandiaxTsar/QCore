package com.egorgoncharov.qcore.runtime.event;

import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.EventContext;
import com.egorgoncharov.qcore.runtime.context.EventContextBuilder;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import io.smallrye.mutiny.subscription.Cancellable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractDeliveryManager<T extends Identifiable<I>, I, C extends AbstractContext<P> & EventContextBuilder<T, I, P>, P> {
    protected final Map<UUID, Cancellable> sources = new ConcurrentHashMap<>();
    protected final Map<UUID, AbstractDeliveryDispatcher<T, I, C, P>> dispatchers = new ConcurrentHashMap<>();

    public void deliver(EventContext<T, I, P> context) {
        dispatchers.forEach((id, dispatcher) -> dispatcher.dispatch(context));
    }

    public UUID registerDispatcher(AbstractDeliveryDispatcher<T, I, C, P> dispatcher) {
        UUID id = UUID.randomUUID();
        dispatchers.put(id, dispatcher);
        return id;
    }

    public void removeDispatcher(UUID id) {
        dispatchers.remove(id);
    }

    public UUID registerSource(AbstractEventBus<T, I, C, P> source) {
        UUID id = UUID.randomUUID();
        Cancellable stream = source.stream().subscribe().with(this::deliver);
        sources.put(id, stream);
        return id;
    }

    public void removeSource(UUID id) {
        Cancellable sub = sources.remove(id);
        if (sub != null) sub.cancel();
    }
}
