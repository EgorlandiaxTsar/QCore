package com.egorgoncharov.qcore.runtime.query.filter;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class NullableValueFilter<T> {
    private T value;
    /*
     * Controls filter behavior in case of null `value`:
     *   {value != null and required}     -> `'AND x = {value}'`
     *   {value != null and not-required} -> `'AND x IS NULL'`
     *   {value == null and required}     -> `'AND x IS NOT NULL'`
     *   {value == null and not-required} -> `'AND x IS NULL'`
     */
    private boolean required;

    protected NullableValueFilter(T value, boolean required) {
        this.value = value;
        this.required = required;
    }

    public void insert(StringBuilder query, String field, Map<String, Object> parameters) {
        if (!required) {
            query.append(" AND ").append(field).append(" IS NULL");
        } else {
            if (value != null) {
                query.append(" AND ").append(field).append(" = :").append(field);
                parameters.put(field, value);
            } else {
                query.append(" AND ").append(field).append(" IS NOT NULL");
            }
        }
    }
}
