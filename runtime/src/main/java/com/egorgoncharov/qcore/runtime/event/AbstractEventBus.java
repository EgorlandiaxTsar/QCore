package com.egorgoncharov.qcore.runtime.event;

import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.EventContext;
import com.egorgoncharov.qcore.runtime.context.EventContextBuilder;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.middleware.ConsumerMiddleware;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;

/*
 * Events bus should be used only for app-local events stream,
 * if a bean must listen to all events (including other nodes),
 * it should use an `AbstractDeliveryDispatcher` instead.
 */
public abstract class AbstractEventBus<T extends Identifiable<I>, I, C extends AbstractContext<P> & EventContextBuilder<T, I, P>, P> implements ConsumerMiddleware<C, P> {
    protected final BroadcastProcessor<EventContext<T, I, P>> processor = BroadcastProcessor.create();

    @Override
    public Uni<Void> process(C context) {
        processor.onNext(context.toEventContext());
        return Uni.createFrom().voidItem();
    }

    public Multi<EventContext<T, I, P>> stream() {
        return processor;
    }
}
