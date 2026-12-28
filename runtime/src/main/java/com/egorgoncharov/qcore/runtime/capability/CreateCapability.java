package com.egorgoncharov.qcore.runtime.capability;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import io.smallrye.mutiny.Uni;

public interface CreateCapability<T extends Identifiable<I>, I, C extends AbstractContext<P>, P> extends Capability<T, C, P, T> {
    @Override
    default Uni<Result<T>> call(T args) {
        return Capability.super.call(args).map(Result::toImmutable);
    }
}
