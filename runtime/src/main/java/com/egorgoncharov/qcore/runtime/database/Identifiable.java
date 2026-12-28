package com.egorgoncharov.qcore.runtime.database;

public interface Identifiable<T> {
    T getId();

    void setId(T id);
}
