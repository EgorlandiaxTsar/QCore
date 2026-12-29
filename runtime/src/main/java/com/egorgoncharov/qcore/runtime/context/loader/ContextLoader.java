package com.egorgoncharov.qcore.runtime.context.loader;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import io.smallrye.mutiny.Uni;

public interface ContextLoader<C extends AbstractContext<P>, P, A> {
    Uni<? extends Result<? extends C>> loadContext(A args);
}
