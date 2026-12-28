package com.egorgoncharov.qcore.runtime.event;

public interface PrincipalFromMetadataReconstructor<P, K, M> {
    P reconstructPrincipal(K principalId, M metadata);
}
