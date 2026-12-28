package com.egorgoncharov.qcore.runtime.query.filter;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@JsonInclude(JsonInclude.Include.ALWAYS)
public class RangeFilter<T> {
    @JsonProperty("min")
    private T min;
    @JsonProperty("max")
    private T max;

    protected RangeFilter(T min, T max) {
        this.min = min;
        this.max = max;
    }

    public void insert(StringBuilder query, String field, Map<String, Object> parameters) {
        if (!isCorrect()) throw new IllegalArgumentException("Range filter is incorrect.");
        if (min != null) {
            String minValueName = "min" + StringUtils.capitalize(field);
            query.append(" AND ").append(field).append(" >= :").append(minValueName);
            parameters.put(minValueName, min);
        }
        if (max != null) {
            String maxValueName = "max" + StringUtils.capitalize(field);
            query.append(" AND ").append(field).append(" <= :").append(maxValueName);
            parameters.put(maxValueName, max);
        }
    }

    public boolean isCorrect() {
        Double min = this.min == null ? null : Double.valueOf(this.min.toString());
        Double max = this.max == null ? null : Double.valueOf(this.max.toString());
        return min == null || max == null || min <= max;
    }
}
