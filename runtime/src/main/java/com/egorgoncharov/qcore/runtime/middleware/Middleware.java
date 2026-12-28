package com.egorgoncharov.qcore.runtime.middleware;

import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import io.smallrye.mutiny.Uni;

@FunctionalInterface
public interface Middleware<R, C extends AbstractContext<P>, P> {
    Uni<R> process(C context);
}
