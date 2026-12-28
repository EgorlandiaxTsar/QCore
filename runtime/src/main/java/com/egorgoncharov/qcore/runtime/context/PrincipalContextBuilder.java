package com.egorgoncharov.qcore.runtime.context;

import io.quarkus.security.identity.SecurityIdentity;

public abstract class PrincipalContextBuilder<P> {
    public abstract PrincipalContext<P> of(SecurityIdentity cia);
}
