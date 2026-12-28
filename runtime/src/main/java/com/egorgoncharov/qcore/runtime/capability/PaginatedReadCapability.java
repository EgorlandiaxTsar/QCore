package com.egorgoncharov.qcore.runtime.capability;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.query.pagination.Page;
import io.smallrye.mutiny.Uni;

public interface PaginatedReadCapability<T extends Identifiable<I>, I, C extends AbstractContext<P>, P, Q> extends Capability<Page<T>, C, P, Q> {
    @Override
    default Uni<Result<Page<T>>> call(Q args) {
        return Capability.super.call(args).map(Result::toImmutable);
    }
}
