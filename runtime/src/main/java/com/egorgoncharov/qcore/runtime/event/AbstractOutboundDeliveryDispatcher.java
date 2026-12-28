package com.egorgoncharov.qcore.runtime.event;

import com.egorgoncharov.qcore.runtime.EntityReflection;
import com.egorgoncharov.qcore.runtime.connection.ConnectionRegistry;
import com.egorgoncharov.qcore.runtime.context.AbstractContext;
import com.egorgoncharov.qcore.runtime.context.EventContext;
import com.egorgoncharov.qcore.runtime.context.EventContextBuilder;
import com.egorgoncharov.qcore.runtime.database.Identifiable;
import com.egorgoncharov.qcore.runtime.middleware.Middleware;
import io.smallrye.mutiny.Uni;

import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

public abstract class AbstractOutboundDeliveryDispatcher<T extends Identifiable<I>, I, C extends AbstractContext<P> & EventContextBuilder<T, I, P>, P, R extends EntityReflection<T>, K, M> extends AbstractDeliveryDispatcher<T, I, C, P> implements OutboundDeliveryResolver<T, I, K>, PrincipalFromMetadataReconstructor<P, K, M> {
    protected abstract ConnectionRegistry<K, M> connectionRegistry();

    protected abstract Middleware<List<Boolean>, EventContext<T, I, P>, P> viewGuard();

    protected abstract R entityReflectionConverter();

    private record Bucket<T extends Identifiable<I>, I, K>(EventModel<T, I> event, CopyOnWriteArrayList<K> receivers) {
    }

    @Override
    public void dispatch(EventContext<T, I, P> context) {
        Map<K, M> connections = connectionRegistry().snapshot();
        if (connections.isEmpty()) return;
        Map<BitSet, Bucket<T, I, K>> buckets = new ConcurrentHashMap<>();
        List<T> targets = context.targets();
        List<Uni<Void>> evaluations = connections.entrySet().stream()
                .map(entry -> {
                    K connectionKey = entry.getKey();
                    P principal = reconstructPrincipal(connectionKey, entry.getValue());
                    EventContext<T, I, P> fullContext = EventContext.<T, I, P>builder()
                            .event(context.getEvent())
                            .targets(targets)
                            .principal(principal)
                            .build();
                    return viewGuard().process(fullContext)
                            .invoke(viewPermissions -> {
                                if (viewPermissions == null || viewPermissions.size() != targets.size()) throw new IllegalStateException("ViewGuard size mismatch with targets.");
                                BitSet mask = IntStream.range(0, targets.size())
                                        .filter(i -> Boolean.TRUE.equals(viewPermissions.get(i)))
                                        .collect(BitSet::new, BitSet::set, BitSet::or);
                                if (mask.isEmpty()) return;
                                buckets.computeIfAbsent(mask, m -> {
                                    List<T> visibleTargets = IntStream.range(0, targets.size())
                                            .filter(m::get)
                                            .mapToObj(targets::get)
                                            .toList();
                                    EventContext<T, I, P> filteredContext = EventContext.<T, I, P>builder()
                                            .event(context.getEvent())
                                            .targets(visibleTargets)
                                            .principal(context.principal())
                                            .build();
                                    return new Bucket<>(transformEventContext(filteredContext), new CopyOnWriteArrayList<>());
                                }).receivers().add(connectionKey);
                            })
                            .onFailure().recoverWithItem(failure -> {
                                handleDispatchFailure(failure, fullContext);
                                return null;
                            })
                            .replaceWithVoid();
                })
                .toList();
        Uni.join()
                .all(evaluations)
                .andCollectFailures()
                .subscribe()
                .with(
                        unused -> buckets.forEach((mask, bucket) -> send(bucket.event(), bucket.receivers())),
                        failure -> handleDispatchFailure(failure, context)
                );
    }

    protected EventModel<T, I> transformEventContext(EventContext<T, I, P> context) {
        return new EventModel<>(
                context.getEvent(),
                context.targets().stream().map(target -> entityReflectionConverter().from(target)).toList()
        );
    }

    protected abstract void handleDispatchFailure(Throwable failure, EventContext<T, I, P> context);
}
