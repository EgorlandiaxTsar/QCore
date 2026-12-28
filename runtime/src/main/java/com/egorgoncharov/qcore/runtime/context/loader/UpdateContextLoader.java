package com.egorgoncharov.qcore.runtime.context.loader;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.PrincipalContext;
import com.egorgoncharov.qcore.runtime.context.UpdateContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.requirements.RequiresCurrentIdentityAssociation;
import com.egorgoncharov.qcore.runtime.requirements.RequiresPrincipalContextBuilder;
import com.egorgoncharov.qcore.runtime.requirements.RequiresRelationalCrudRepository;
import io.smallrye.mutiny.Uni;

public interface UpdateContextLoader<T extends Identifiable<I>, I, P> extends ContextLoader<UpdateContext<T, I, P>, P, T>, RequiresCurrentIdentityAssociation, RequiresRelationalCrudRepository<T, I>, RequiresPrincipalContextBuilder<P> {
    @Override
    default Uni<Result<? extends UpdateContext<T, I, P>>> loadContext(T args) {
        return currentIdentityAssociation().getDeferredIdentity().chain(identity -> {
            PrincipalContext<P> principal = principalContextBuilder().of(identity);
            if (principal == null) return Uni.createFrom().failure(new QCoreException(Result.<UpdateContext<T, I, P>>is(null, "Failed to authenticate.", 403)));
            return repository().findById(args.getId()).chain(existing -> {
                if (existing == null) return Uni.createFrom().failure(new QCoreException(Result.<UpdateContext<T, I, P>>is(null, "Item was not found.", 404)));
                UpdateContext<T, I, P> context = UpdateContext.<T, I, P>builder()
                        .oldEntity(existing)
                        .newEntity(args)
                        .principal(principal.principal())
                        .build();
                return Result.ok(context).toUni();
            });
        });
    }
}
