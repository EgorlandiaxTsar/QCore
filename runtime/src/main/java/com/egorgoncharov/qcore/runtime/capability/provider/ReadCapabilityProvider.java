package com.egorgoncharov.qcore.runtime.capability.provider;

import com.egorgoncharov.qcore.runtime.capability.ReadCapability;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;

public interface ReadCapabilityProvider<T extends Identifiable<I>, I, C extends AbstractContext<P>, P, Q> {
    ReadCapability<T, I, C, P, Q> readCapability();
}
