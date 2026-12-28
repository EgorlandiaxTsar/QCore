package com.egorgoncharov.qcore.runtime.query.filter;

public class LongRangeFilter extends RangeFilter<Long> {
    protected LongRangeFilter(Long min, Long max) {
        super(min, max);
    }
}
