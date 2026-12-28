package com.egorgoncharov.qcore.runtime.context.loader;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.CreationContext;
import com.egorgoncharov.qcore.runtime.context.PrincipalContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.requirements.RequiresCurrentIdentityAssociation;
import com.egorgoncharov.qcore.runtime.requirements.RequiresIdGenerator;
import com.egorgoncharov.qcore.runtime.requirements.RequiresPrincipalContextBuilder;
import com.egorgoncharov.qcore.runtime.requirements.RequiresRelationalCrudRepository;
import io.smallrye.mutiny.Uni;

public interface CreateContextLoader<T extends Identifiable<I>, I, P> extends ContextLoader<CreationContext<T, I, P>, P, T>, RequiresCurrentIdentityAssociation, RequiresRelationalCrudRepository<T, I>, RequiresPrincipalContextBuilder<P>, RequiresIdGenerator<I> {
    @Override
    default Uni<Result<? extends CreationContext<T, I, P>>> loadContext(T args) {
        return currentIdentityAssociation().getDeferredIdentity().chain(identity -> {
            PrincipalContext<P> principal = principalContextBuilder().of(identity);
            if (principal == null) return Uni.createFrom().failure(new QCoreException(Result.<CreationContext<T, I, P>>is(null, "Failed to authenticate.", 403)));
            args.setId(generateId());
            CreationContext<T, I, P> context = CreationContext.<T, I, P>builder()
                    .entity(args)
                    .principal(principal.principal())
                    .build();
            return Result.ok(context).toUni();
        });
    }
}
