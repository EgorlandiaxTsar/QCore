package com.egorgoncharov.qcore.runtime.context;

import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.query.pagination.Page;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Getter
public class QueryContext<T extends Identifiable<I>, I, P> extends ViewContext<T, I, P> {
    private final Page<T> results;

    @Override
    public List<T> targets() {
        return results.getItems();
    }
}
