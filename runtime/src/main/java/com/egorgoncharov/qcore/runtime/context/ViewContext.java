package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter
public abstract class ViewContext<T extends Identifiable<I>, I, P> extends AbstractContext<P> {
    public abstract List<T> targets();
}
