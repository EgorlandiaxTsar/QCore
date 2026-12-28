package com.egorgoncharov.qcore.runtime.query.filter;

public class IntegerRangeFilter extends RangeFilter<Integer> {
    protected IntegerRangeFilter(Integer min, Integer max) {
        super(min, max);
    }
}
