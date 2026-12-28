package com.egorgoncharov.qcore.runtime.context.loader;

import com.egorgoncharov.qcore.runtime.context.QueryContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.requirements.RequiresCurrentIdentityAssociation;
import com.egorgoncharov.qcore.runtime.requirements.RequiresPrincipalContextBuilder;
import com.egorgoncharov.qcore.runtime.requirements.RequiresRelationalCrudRepository;

public interface ReadContextLoader<T extends Identifiable<I>, I, P, Q> extends ContextLoader<QueryContext<T, I, P>, P, Q>, RequiresCurrentIdentityAssociation, RequiresRelationalCrudRepository<T, I>, RequiresPrincipalContextBuilder<P> {
}
