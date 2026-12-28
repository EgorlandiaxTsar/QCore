package com.egorgoncharov.qcore.runtime;

public interface EntityReflection<T> {
    T to();

    EntityReflection<T> from(T o);
}
