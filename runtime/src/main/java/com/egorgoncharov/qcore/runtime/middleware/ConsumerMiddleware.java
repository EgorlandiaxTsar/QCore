package com.egorgoncharov.qcore.runtime.middleware;

import com.egorgoncharov.qcore.runtime.context.AbstractContext;

@FunctionalInterface
public interface ConsumerMiddleware<C extends AbstractContext<P>, P> extends Middleware<Void, C, P> {
}
