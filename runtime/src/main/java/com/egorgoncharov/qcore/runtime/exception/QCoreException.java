package com.egorgoncharov.qcore.runtime.exception;

import com.egorgoncharov.qcore.runtime.Result;

import java.util.Objects;

public class QCoreException extends RuntimeException {
    private final Result<?> result;

    public QCoreException(Result<?> result) {
        super(result.message());
        this.result = Objects.requireNonNull(result, "Result cannot be null.");
    }

    public QCoreException(Result<?> result, Throwable t) {
        super(result.message(), t);
        this.result = Objects.requireNonNull(result, "Result cannot be null.");
    }

    @SuppressWarnings("unchecked")
    public <T> Result<T> getResult() {
        return (Result<T>) result;
    }
}
