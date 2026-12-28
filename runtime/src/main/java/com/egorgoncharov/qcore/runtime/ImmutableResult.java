package com.egorgoncharov.qcore.runtime;

public class ImmutableResult<T> extends Result<T> {
    protected ImmutableResult(T result, String message, int code, long timestamp) {
        super(result, message, code, timestamp);
    }

    @Override
    public void setResult(T result) {
        throw new UnsupportedOperationException("This result is unmodifiable");
    }

    @Override
    public void setMessage(String message) {
        throw new UnsupportedOperationException("This result is unmodifiable");
    }

    @Override
    public void setCode(int code) {
        throw new UnsupportedOperationException("This result is unmodifiable");
    }

    @Override
    public void setTimestamp(long timestamp) {
        throw new UnsupportedOperationException("This result is unmodifiable");
    }
}
