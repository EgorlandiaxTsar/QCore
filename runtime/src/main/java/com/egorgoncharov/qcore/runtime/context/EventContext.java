package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.event.EventType;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
public class EventContext<T extends Identifiable<I>, I, P> extends ViewContext<T, I, P> {
    private final List<T> targets;
    @Getter
    private final EventType event;

    @Override
    public List<T> targets() {
        return targets;
    }
}
