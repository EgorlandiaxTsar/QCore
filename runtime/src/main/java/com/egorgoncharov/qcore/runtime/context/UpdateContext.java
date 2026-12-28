package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.event.EventType;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter
public class UpdateContext<T extends Identifiable<I>, I, P> extends AbstractContext<P> implements EventContextBuilder<T, I, P> {
    T oldEntity;
    T newEntity;

    @Override
    public EventContext<T, I, P> toEventContext() {
        return EventContext.<T, I, P>builder()
                .targets(List.of(newEntity))
                .event(EventType.UPDATED)
                .principal(principal())
                .build();
    }
}
