package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.event.EventType;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter
public class CreationContext<T extends Identifiable<I>, I, A> extends AbstractContext<A> implements EventContextBuilder<T, I, A> {
    private final T entity;

    @Override
    public EventContext<T, I, A> toEventContext() {
        return EventContext.<T, I, A>builder()
                .targets(List.of(entity))
                .event(EventType.CREATED)
                .principal(principal())
                .build();
    }
}
