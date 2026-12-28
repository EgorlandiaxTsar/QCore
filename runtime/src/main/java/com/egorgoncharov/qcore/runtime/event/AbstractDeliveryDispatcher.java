package com.egorgoncharov.qcore.runtime.event;

import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.EventContext;
import com.egorgoncharov.qcore.runtime.context.EventContextBuilder;
import com.egorgoncharov.qcore.runtime.database.Identifiable;

public abstract class AbstractDeliveryDispatcher<T extends Identifiable<I>, I, C extends AbstractContext<P> & EventContextBuilder<T, I, P>, P> {
    protected abstract AbstractDeliveryManager<T, I, C, P> deliveryManager();

    protected void start() {
        deliveryManager().registerDispatcher(this);
    }

    public abstract void dispatch(EventContext<T, I, P> context);
}
