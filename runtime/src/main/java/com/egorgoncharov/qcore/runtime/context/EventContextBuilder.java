package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;

public interface EventContextBuilder<T extends Identifiable<I>, I, P> {
    EventContext<T, I, P> toEventContext();
}
