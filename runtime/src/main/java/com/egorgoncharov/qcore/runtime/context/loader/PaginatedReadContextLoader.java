package com.egorgoncharov.qcore.runtime.context.loader;

import com.egorgoncharov.qcore.runtime.Result;
import com.egorgoncharov.qcore.runtime.context.PrincipalContext;
import com.egorgoncharov.qcore.runtime.context.QueryContext;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.exception.QCoreException;
import com.egorgoncharov.qcore.runtime.query.PaginatedQuery;
import com.egorgoncharov.qcore.runtime.query.pagination.Page;
import com.egorgoncharov.qcore.runtime.query.pagination.Pagination;
import io.smallrye.mutiny.Uni;

import java.util.Map;

public interface PaginatedReadContextLoader<T extends Identifiable<I>, I, P, Q extends PaginatedQuery<G>, G extends Pagination> extends ReadContextLoader<T, I, P, Q> {
    default Uni<Result<? extends QueryContext<T, I, P>>> executePaginatedQuery(String sql, Map<String, Object> parameters, Q query) {
        return currentIdentityAssociation().getDeferredIdentity().chain(identity -> {
            PrincipalContext<P> principal = principalContextBuilder().of(identity);
            if (principal == null) return Uni.createFrom().failure(new QCoreException(Result.<QueryContext<T, I, P>>is(null, "Failed to authenticate.", 403)));
            return repository()
                    .find(sql, parameters)
                    .page(io.quarkus.panache.common.Page.of(query.pagination().getPage(), query.pagination().getLimit())).list()
                    .chain(items -> repository()
                            .count(sql, parameters)
                            .map(count -> new Page<>(items, count, query.pagination().getLimit(), query.pagination().getPage()))
                    )
                    .flatMap(page -> Result.ok(QueryContext.<T, I, P>builder()
                            .results(page)
                            .principal(principal.principal())
                            .build()
                    ).toUni());
        });
    }
}
