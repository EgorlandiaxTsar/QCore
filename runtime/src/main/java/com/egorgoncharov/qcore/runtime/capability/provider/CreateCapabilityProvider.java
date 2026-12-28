package com.egorgoncharov.qcore.runtime.capability.provider;

import com.egorgoncharov.qcore.runtime.capability.CreateCapability;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;

public interface CreateCapabilityProvider<T extends Identifiable<I>, I, C extends AbstractContext<P>, P> {
    CreateCapability<T, I, C, P> createCapability();
}
