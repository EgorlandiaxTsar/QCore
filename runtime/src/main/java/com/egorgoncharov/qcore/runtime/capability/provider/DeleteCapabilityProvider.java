package com.egorgoncharov.qcore.runtime.capability.provider;

import com.egorgoncharov.qcore.runtime.capability.DeleteCapability;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;

public interface DeleteCapabilityProvider<T extends Identifiable<I>, I, C extends AbstractContext<P>, P> {
    DeleteCapability<T, I, C, P> deleteCapability();
}
