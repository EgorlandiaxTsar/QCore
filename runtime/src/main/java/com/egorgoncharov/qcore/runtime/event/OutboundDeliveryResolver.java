package com.egorgoncharov.qcore.runtime.event;

import com.egorgoncharov.qcore.runtime.database.Identifiable;

import java.util.List;

@FunctionalInterface
public interface OutboundDeliveryResolver<T extends Identifiable<I>, I, K> {
    void send(EventModel<T, I> event, List<K> receivers);
}
