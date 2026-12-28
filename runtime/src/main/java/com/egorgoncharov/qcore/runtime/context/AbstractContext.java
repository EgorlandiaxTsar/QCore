package com.egorgoncharov.qcore.runtime.context;

import lombok.experimental.SuperBuilder;

@SuperBuilder
public abstract class AbstractContext<P> implements PrincipalContext<P> {
    private final P principal;

    @Override
    public P principal() {
        return principal;
    }
}
