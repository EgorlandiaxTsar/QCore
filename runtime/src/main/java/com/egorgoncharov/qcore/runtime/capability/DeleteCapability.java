package com.egorgoncharov.qcore.runtime.capability;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import io.smallrye.mutiny.Uni;

import java.util.Collections;
import java.util.List;

public interface DeleteCapability<T extends Identifiable<I>, I, C extends AbstractContext<P>, P> extends Capability<List<T>, C, P, List<T>> {
    @Override
    default Uni<Result<List<T>>> call(List<T> args) {
        return Capability.super.call(args).map(Result::toImmutable);
    }

    default Uni<Result<T>> call(T args) {
        return call(Collections.singletonList(args)).map(result -> Result.is(
                result.result() == null || result.result().isEmpty() ? null : result.result().getFirst(),
                result.message(),
                result.code()
        ).toImmutable());
    }
}
