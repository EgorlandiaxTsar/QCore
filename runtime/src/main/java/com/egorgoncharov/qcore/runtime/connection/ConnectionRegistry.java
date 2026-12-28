package com.egorgoncharov.qcore.runtime.connection;

import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

public interface ConnectionRegistry<K, M> {
    void register(K key, M metadata);

    Optional<M> get(K key);

    void unregister(K key);

    void update(K key, M metadata);

    void replaceAll(BiFunction<K, M, M> remapper);

    Map<K, M> snapshot();
}
