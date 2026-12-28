package com.egorgoncharov.qcore.runtime;

import io.smallrye.mutiny.Uni;
import lombok.Setter;

@Setter
public class Result<T> {
    private T result;
    private String message;
    private int code;
    private long timestamp;

    public static <T> Result<T> is(T result, String message, int code) {
        return new Result<>(result, message, code, System.currentTimeMillis());
    }

    public static <T> Result<T> is(T result, int code) {
        return is(result, null, code);
    }

    public static <T> Result<T> ok(T result) {
        return is(result, null, 0);
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    protected Result(T result, String message, int code, long timestamp) {
        this.result = result;
        this.message = message;
        this.code = code;
        this.timestamp = timestamp;
    }

    public Uni<Result<T>> toUni() {
        return Uni.createFrom().item(this);
    }

    public Result<Void> voidCast() {
        return new Result<>(null, message, code, timestamp);
    }

    public <E> Result<E> nullCast() {
        return new Result<>(null, message, code, timestamp);
    }

    public boolean success() {
        return code == 0;
    }

    public boolean failure() {
        return !success();
    }

    public ImmutableResult<T> toImmutable() {
        return new ImmutableResult<>(result, message, code, timestamp);
    }

    public T result() {
        return result;
    }

    public String message() {
        return message;
    }

    public int code() {
        return code;
    }

    public long timestamp() {
        return timestamp;
    }
}
