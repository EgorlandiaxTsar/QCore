package com.egorgoncharov.qcore.runtime.query.filter;

public class DoubleRangeFilter extends RangeFilter<Double> {
    protected DoubleRangeFilter(Double min, Double max) {
        super(min, max);
    }
}
