package com.egorgoncharov.qcore.runtime.capability;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import io.smallrye.mutiny.Uni;

import java.util.List;

public interface ReadCapability<T extends Identifiable<I>, I, C extends AbstractContext<P>, P, Q> extends Capability<List<T>, C, P, Q> {
    @Override
    default Uni<Result<List<T>>> call(Q args) {
        return Capability.super.call(args).map(Result::toImmutable);
    }
}
