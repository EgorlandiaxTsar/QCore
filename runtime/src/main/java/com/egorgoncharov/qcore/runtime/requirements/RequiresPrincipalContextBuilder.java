package com.egorgoncharov.qcore.runtime.requirements;

import com.egorgoncharov.qcore.runtime.context.PrincipalContextBuilder;

public interface RequiresPrincipalContextBuilder<P> {
    PrincipalContextBuilder<P> principalContextBuilder();
}
