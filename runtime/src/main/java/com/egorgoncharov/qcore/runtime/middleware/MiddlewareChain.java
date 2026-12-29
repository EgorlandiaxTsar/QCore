package com.egorgoncharov.qcore.runtime.middleware;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class MiddlewareChain<R, C extends AbstractContext<P>, P> {
    protected final List<Middleware<?, ? super C, P>> middlewares = new ArrayList<>();
    protected final List<Middleware<?, ? super C, P>> pre = new ArrayList<>();
    protected final List<Middleware<?, ? super C, P>> post = new ArrayList<>();

    protected volatile Middleware<Result<R>, C, P> yield = null;
    protected volatile Integer yieldIdx = null;

    protected boolean locked = false;

    public synchronized MiddlewareChain<R, C, P> chain(Middleware<?, C, P> middleware) {
        if (locked) throw new UnsupportedOperationException("This chain is already locked.");
        Objects.requireNonNull(middleware, "Middleware cannot be null.");
        this.middlewares.add(middleware);
        return this;
    }

    public synchronized MiddlewareChain<R, C, P> yield(Middleware<Result<R>, C, P> yield) {
        if (locked) throw new UnsupportedOperationException("This chain is already locked.");
        Objects.requireNonNull(yield, "Yield function cannot be null.");
        if (this.yield != null) throw new IllegalArgumentException("Yield function was already configured.");
        this.yield = yield;
        this.yieldIdx = this.middlewares.size();
        return this;
    }

    public Uni<Result<R>> execute(C context) {
        if (!locked) throw new UnsupportedOperationException("The chain should be locked before using it.");
        Objects.requireNonNull(context, "Context cannot be null.");
        Uni<Void> pipeline = compile(pre, context);
        if (this.yield == null || this.yieldIdx == null) return pipeline.replaceWith(Result.ok());
        return pipeline
                .chain(() -> this.yield.process(context))
                .map(result -> {
                    if (result.success() && !post.isEmpty()) compile(post, context)
                            .runSubscriptionOn(Infrastructure.getDefaultExecutor())
                            .subscribe()
                            .with(
                                    unused -> {
                                    },
                                    failure -> handleAsyncFailure(failure, context)
                            );
                    return result;
                });
    }

    public synchronized MiddlewareChain<R, C, P> lock() {
        if (this.locked) return this;
        cachePrePostYield();
        this.locked = true;
        return this;
    }

    protected abstract void handleAsyncFailure(Throwable failure, C context);

    protected void cachePrePostYield() {
        if (this.yield != null && this.yieldIdx != null) {
            pre.addAll(middlewares.subList(0, yieldIdx));
            post.addAll(middlewares.subList(yieldIdx, middlewares.size()));
        } else {
            pre.addAll(middlewares);
        }
    }

    protected Uni<Void> compile(List<Middleware<?, ? super C, P>> middlewares, C context) {
        Uni<Void> current = Uni.createFrom().voidItem();
        for (Middleware<?, ? super C, P> middleware : middlewares) current = current.chain(() -> middleware.process(context).replaceWithVoid());
        return current;
    }
}
