package com.egorgoncharov.qcore.runtime.context.loader;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.DeleteContext;
import com.egorgoncharov.qcore.runtime.context.PrincipalContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.requirements.RequiresCurrentIdentityAssociation;
import com.egorgoncharov.qcore.runtime.requirements.RequiresPrincipalContextBuilder;
import com.egorgoncharov.qcore.runtime.requirements.RequiresRelationalCrudRepository;
import io.smallrye.mutiny.Uni;

import java.util.List;

public interface DeleteContextLoader<T extends Identifiable<I>, I, P> extends ContextLoader<DeleteContext<T, I, P>, P, List<T>>, RequiresCurrentIdentityAssociation, RequiresRelationalCrudRepository<T, I>, RequiresPrincipalContextBuilder<P> {
    @Override
    default Uni<Result<? extends DeleteContext<T, I, P>>> loadContext(List<T> args) {
        return currentIdentityAssociation().getDeferredIdentity().chain(identity -> {
            PrincipalContext<P> principal = principalContextBuilder().of(identity);
            if (principal == null) return Uni.createFrom().failure(new QCoreException(Result.<DeleteContext<T, I, P>>is(null, "Failed to authenticate.", 403)));
            return repository().findById(args.stream().map(T::getId).toList()).chain(items -> {
                if (items.size() != args.size()) return Uni.createFrom().failure(new QCoreException(Result.<DeleteContext<T, I, P>>is(null, "No items were found.", 404)));
                DeleteContext<T, I, P> context = DeleteContext.<T, I, P>builder()
                        .entities(args)
                        .principal(principal.principal())
                        .build();
                return Result.ok(context).toUni();
            });
        });
    }
}
