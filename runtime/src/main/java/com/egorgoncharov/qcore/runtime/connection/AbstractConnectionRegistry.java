package com.egorgoncharov.qcore.runtime.connection;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;

public abstract class AbstractConnectionRegistry<K, M> implements ConnectionRegistry<K, M> {
    private final ConcurrentHashMap<K, Entry<M>> connections = new ConcurrentHashMap<>();

    private record Entry<M>(M metadata, AtomicInteger refs) {
    }

    @Override
    public Optional<M> get(K key) {
        return Optional.ofNullable(connections.get(key)).map(m -> m.metadata).or(Optional::empty);
    }

    @Override
    public void register(K key, M metadata) {
        connections.compute(key, (k, existing) -> {
            if (existing == null) return new Entry<>(metadata, new AtomicInteger(1));
            existing.refs().incrementAndGet();
            return existing;
        });
    }

    @Override
    public void unregister(K key) {
        connections.computeIfPresent(key, (k, existing) -> existing.refs().decrementAndGet() <= 0 ? null : existing);
    }

    @Override
    public void update(K key, M metadata) {
        connections.computeIfPresent(key, (k, existing) -> new Entry<>(metadata, existing.refs()));
    }

    @Override
    public void replaceAll(BiFunction<K, M, M> remapper) {
        connections.replaceAll((k, existing) -> new Entry<>(remapper.apply(k, existing.metadata()), existing.refs()));
    }

    @Override
    public Map<K, M> snapshot() {
        Map<K, M> copy = new HashMap<>(connections.size());
        connections.forEach((k, entry) -> copy.put(k, entry.metadata()));
        return Collections.unmodifiableMap(copy);
    }
}
