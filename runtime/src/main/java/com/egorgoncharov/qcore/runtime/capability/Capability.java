package com.egorgoncharov.qcore.runtime.capability;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.loader.ContextLoader;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.middleware.MiddlewareChain;
import io.smallrye.mutiny.Uni;

public interface Capability<R, C extends AbstractContext<P>, P, A> {
    default Uni<Result<R>> call(A args) {
        return contextLoader()
                .loadContext(args)
                .chain(result -> middlewareChain().execute(result.result()))
                .onFailure(QCoreException.class)
                .recoverWithItem(QCoreException::getResult);
    }

    MiddlewareChain<R, C, P> middlewareChain();

    ContextLoader<C, P, A> contextLoader();
}
