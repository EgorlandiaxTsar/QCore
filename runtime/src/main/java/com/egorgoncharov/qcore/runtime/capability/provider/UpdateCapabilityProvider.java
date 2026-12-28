package com.egorgoncharov.qcore.runtime.capability.provider;

import com.egorgoncharov.qcore.runtime.capability.UpdateCapability;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;

public interface UpdateCapabilityProvider<T extends Identifiable<I>, I, C extends AbstractContext<P>, P> {
    UpdateCapability<T, I, C, P> updateCapability();
}
