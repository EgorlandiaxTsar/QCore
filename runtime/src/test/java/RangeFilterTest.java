import com.egorgoncharov.qcore.runtime.query.filter.RangeFilter;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RangeFilterTest {
    private static class TestRangeFilter<T> extends RangeFilter<T> {
        TestRangeFilter(T min, T max) {
            super(min, max);
        }
    }

    @Test
    void shouldValidateCorrectBoundsIncludingEqualMinMax() {
        assertTrue(new TestRangeFilter<>(10, 20).isCorrect());
        assertTrue(new TestRangeFilter<>(15, 15).isCorrect(), "min == max should be valid");
        assertTrue(new TestRangeFilter<>(null, 20).isCorrect());
        assertTrue(new TestRangeFilter<>(10, null).isCorrect());
        assertTrue(new TestRangeFilter<Integer>(null, null).isCorrect());
        assertFalse(new TestRangeFilter<>(25, 10).isCorrect());
    }

    @Test
    void shouldInsertSqlClausesAndParametersForBothBounds() {
        TestRangeFilter<Integer> filter = new TestRangeFilter<>(10, 50);
        StringBuilder query = new StringBuilder("SELECT * FROM books WHERE 1=1");
        Map<String, Object> params = new HashMap<>();
        filter.insert(query, "price", params);
        assertEquals("SELECT * FROM books WHERE 1=1 AND price >= :minPrice AND price <= :maxPrice", query.toString());
        assertEquals(2, params.size());
        assertEquals(10, params.get("minPrice"));
        assertEquals(50, params.get("maxPrice"));
    }

    @Test
    void shouldInsertOnlyNonNullBound() {
        TestRangeFilter<Double> maxOnly = new TestRangeFilter<>(null, 99.9);
        StringBuilder query = new StringBuilder("WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        maxOnly.insert(query, "rating", params);

        assertEquals("WHERE 1=1 AND rating <= :maxRating", query.toString());
        assertEquals(1, params.size());
        assertEquals(99.9, params.get("maxRating"));
    }

    @Test
    void shouldThrowWhenInsertingInvalidRange() {
        TestRangeFilter<Integer> invalid = new TestRangeFilter<>(100, 10);
        assertThrows(IllegalArgumentException.class,
                () -> invalid.insert(new StringBuilder(), "pages", new HashMap<>()));
    }
}
