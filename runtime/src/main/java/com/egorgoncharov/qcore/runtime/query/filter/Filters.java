package com.egorgoncharov.qcore.runtime.query.filter;

public class Filters {
    public static <T> RangeFilter<T> newRangeFilter(T min, T max) {
        RangeFilter<T> filter = new RangeFilter<>(min, max);
        if (!filter.isCorrect()) throw new IllegalArgumentException("Range filter is incorrect.");
        return filter;
    }

    public static IntegerRangeFilter newIntegerRangeFilter(int min, int max) {
        return (IntegerRangeFilter) Filters.newRangeFilter(min, max);
    }

    public static LongRangeFilter newLongRangeFilter(long min, long max) {
        return (LongRangeFilter) Filters.newRangeFilter(min, max);
    }

    public static DoubleRangeFilter newDoubleRangeFilter(double min, double max) {
        return (DoubleRangeFilter) Filters.newRangeFilter(min, max);
    }

    public static <T> NullableValueFilter<T> newNullableValueFilter(T value, boolean required) {
        return new NullableValueFilter<>(value, required);
    }

    public static <T> NullableValueFilter<T> newNullableValueFilter(boolean required) {
        return newNullableValueFilter(null, required);
    }
}
