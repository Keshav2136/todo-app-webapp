package com.keshav.todo;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class TodoServiceTest {
    @Test void createToggleAndStats() {
        var s = new TodoService();
        var a = s.create("Revise BE", "market structures", TodoService.Priority.HIGH, LocalDate.now().minusDays(1));
        s.create("DSA practice", "", TodoService.Priority.MEDIUM, null);
        assertEquals(1, s.stats().get("overdue"));
        assertTrue(s.toggle(a.id()).orElseThrow().done());
        assertEquals(1, s.stats().get("done"));
        assertEquals(0, s.stats().get("overdue"));
    }
    @Test void filtersAndSearch() {
        var s = new TodoService();
        s.create("Buy notebook", "stationery", TodoService.Priority.LOW, null);
        s.create("Java project", "spring boot", TodoService.Priority.HIGH, null);
        assertEquals(1, s.list(null, TodoService.Priority.HIGH, null).size());
        assertEquals(1, s.list(null, null, "spring").size());
        assertEquals(2, s.list(false, null, null).size());
    }
    @Test void updateKeepsUnsetFields() {
        var s = new TodoService();
        var a = s.create("Old", "desc", TodoService.Priority.LOW, null);
        var b = s.update(a.id(), "New", null, null, null, null).orElseThrow();
        assertEquals("New", b.title()); assertEquals("desc", b.description());
    }
}
