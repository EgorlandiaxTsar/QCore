import com.egorgoncharov.qcore.runtime.query.pagination.Page;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageTest {
    @Test
    void shouldComputePaginationMetadataCorrectly() {
        Page<String> firstPage = new Page<>(List.of("a", "b", "c"), 10, 3, 0);
        assertEquals(4, firstPage.getPagesCount());
        assertEquals(0, firstPage.getFromIndex());
        assertEquals(3, firstPage.getToIndex());
        assertTrue(firstPage.isStart());
        assertFalse(firstPage.isEnd());
    }

    @Test
    void shouldComputeLastPageWithPartialItems() {
        Page<String> lastPage = new Page<>(List.of("j"), 10, 3, 3);
        assertEquals(4, lastPage.getPagesCount());
        assertEquals(9, lastPage.getFromIndex());
        assertEquals(10, lastPage.getToIndex());
        assertFalse(lastPage.isStart());
        assertTrue(lastPage.isEnd());
    }

    @Test
    void shouldHandleEmptyResultsGracefully() {
        Page<String> empty = new Page<>(List.of(), 0, 10, 0);
        assertEquals(1, empty.getPagesCount());
        assertEquals(0, empty.getFromIndex());
        assertEquals(0, empty.getToIndex());
        assertTrue(empty.isStart());
        assertTrue(empty.isEnd());
    }

    @Test
    void shouldRecalculateOnSetPageAndRejectOutOfBounds() {
        Page<String> page = new Page<>(List.of("a", "b"), 6, 2, 0);
        page.setPage(2);
        assertEquals(4, page.getFromIndex());
        assertEquals(6, page.getToIndex());
        assertFalse(page.isStart());
        assertTrue(page.isEnd());
        assertThrows(IndexOutOfBoundsException.class, () -> page.setPage(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> page.setPage(3));
    }

    @Test
    void shouldRejectZeroOrNegativeLimit() {
        assertThrows(IllegalArgumentException.class, () -> new Page<>(List.of(), 10, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Page<>(List.of(), 10, -5, 0));
    }
}
