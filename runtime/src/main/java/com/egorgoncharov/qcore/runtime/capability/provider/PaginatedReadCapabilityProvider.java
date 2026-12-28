package com.egorgoncharov.qcore.runtime.capability.provider;

import com.egorgoncharov.qcore.runtime.capability.PaginatedReadCapability;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;

public interface PaginatedReadCapabilityProvider<T extends Identifiable<I>, I, C extends AbstractContext<P>, P, Q> {
    PaginatedReadCapability<T, I, C, P, Q> paginatedReadCapability();
}
