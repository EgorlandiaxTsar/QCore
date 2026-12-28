package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.event.EventType;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter
public class DeleteContext<T extends Identifiable<I>, I, P> extends AbstractContext<P> implements EventContextBuilder<T, I, P> {
    private final List<T> entities;

    @Override
    public EventContext<T, I, P> toEventContext() {
        return EventContext.<T, I, P>builder()
                .targets(entities)
                .event(EventType.DELETED)
                .principal(principal())
                .build();
    }
}
