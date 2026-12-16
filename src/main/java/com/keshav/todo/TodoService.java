package com.keshav.todo;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TodoService {
    public enum Priority { LOW, MEDIUM, HIGH }
    public record Todo(long id, String title, String description, boolean done,
                       Priority priority, LocalDate dueDate, Instant createdAt) {}

    private final Map<Long, Todo> store = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public Todo create(String title, String description, Priority priority, LocalDate dueDate) {
        Todo todo = new Todo(ids.incrementAndGet(), title.trim(),
            description == null ? "" : description.trim(), false,
            priority == null ? Priority.MEDIUM : priority, dueDate, Instant.now());
        store.put(todo.id(), todo);
        return todo;
    }

    public List<Todo> list(Boolean done, Priority priority, String query) {
        String q = query == null ? null : query.toLowerCase();
        return store.values().stream()
            .filter(x -> done == null || x.done() == done)
            .filter(x -> priority == null || x.priority() == priority)
            .filter(x -> q == null || x.title().toLowerCase().contains(q)
                                      || x.description().toLowerCase().contains(q))
            .sorted(Comparator.comparing(Todo::done)
                    .thenComparing(Todo::dueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Todo::id))
            .toList();
    }

    public Optional<Todo> get(long id) { return Optional.ofNullable(store.get(id)); }

    public Optional<Todo> update(long id, String title, String description,
                                 Boolean done, Priority priority, LocalDate dueDate) {
        return Optional.ofNullable(store.computeIfPresent(id, (k, old) -> new Todo(id,
            title == null ? old.title() : title.trim(),
            description == null ? old.description() : description.trim(),
            done == null ? old.done() : done,
            priority == null ? old.priority() : priority,
            dueDate == null ? old.dueDate() : dueDate, old.createdAt())));
    }

    public Optional<Todo> toggle(long id) {
        return Optional.ofNullable(store.computeIfPresent(id, (k, old) -> new Todo(id,
            old.title(), old.description(), !old.done(), old.priority(),
            old.dueDate(), old.createdAt())));
    }

    public boolean delete(long id) { return store.remove(id) != null; }

    public Map<String, Long> stats() {
        long done = store.values().stream().filter(Todo::done).count();
        long overdue = store.values().stream()
            .filter(x -> !x.done() && x.dueDate() != null
                         && x.dueDate().isBefore(LocalDate.now())).count();
        return Map.of("total", (long) store.size(), "done", done,
                      "pending", store.size() - done, "overdue", overdue);
    }
}
