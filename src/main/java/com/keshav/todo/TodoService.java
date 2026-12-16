package com.keshav.todo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Todo store. In Spring, backed by JPA: in-memory H2 by default, real
 * PostgreSQL/Supabase under the `postgres` profile (see README). The
 * no-arg constructor keeps a plain in-memory map for unit tests.
 */
@Service
public class TodoService {
    public enum Priority { LOW, MEDIUM, HIGH }
    public record Todo(long id, String title, String description, boolean done,
                       Priority priority, LocalDate dueDate, Instant createdAt) {}

    private final TodoRepository repository; // null in unit-test in-memory mode
    private final Map<Long, Todo> store = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public TodoService() { this.repository = null; }

    @Autowired
    public TodoService(TodoRepository repository) { this.repository = repository; }

    @Transactional
    public Todo create(String title, String description, Priority priority, LocalDate dueDate) {
        String cleanTitle = title.trim();
        String cleanDescription = description == null ? "" : description.trim();
        Priority cleanPriority = priority == null ? Priority.MEDIUM : priority;
        if (repository != null) {
            return repository.save(new TodoEntity(cleanTitle, cleanDescription,
                    cleanPriority, dueDate, Instant.now())).toRecord();
        }
        Todo todo = new Todo(ids.incrementAndGet(), cleanTitle, cleanDescription, false,
                cleanPriority, dueDate, Instant.now());
        store.put(todo.id(), todo);
        return todo;
    }

    private List<Todo> all() {
        return repository != null
                ? repository.findAll().stream().map(TodoEntity::toRecord).toList()
                : List.copyOf(store.values());
    }

    public List<Todo> list(Boolean done, Priority priority, String query) {
        String q = query == null ? null : query.toLowerCase();
        return all().stream()
            .filter(x -> done == null || x.done() == done)
            .filter(x -> priority == null || x.priority() == priority)
            .filter(x -> q == null || x.title().toLowerCase().contains(q)
                                      || x.description().toLowerCase().contains(q))
            .sorted(Comparator.comparing(Todo::done)
                    .thenComparing(Todo::dueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Todo::id))
            .toList();
    }

    public Optional<Todo> get(long id) {
        return repository != null
                ? repository.findById(id).map(TodoEntity::toRecord)
                : Optional.ofNullable(store.get(id));
    }

    @Transactional
    public Optional<Todo> update(long id, String title, String description,
                                 Boolean done, Priority priority, LocalDate dueDate) {
        if (repository != null) {
            return repository.findById(id).map(e -> {
                if (title != null) e.title = title.trim();
                if (description != null) e.description = description.trim();
                if (done != null) e.done = done;
                if (priority != null) e.priority = priority;
                if (dueDate != null) e.dueDate = dueDate;
                return repository.save(e).toRecord();
            });
        }
        return Optional.ofNullable(store.computeIfPresent(id, (k, old) -> new Todo(id,
            title == null ? old.title() : title.trim(),
            description == null ? old.description() : description.trim(),
            done == null ? old.done() : done,
            priority == null ? old.priority() : priority,
            dueDate == null ? old.dueDate() : dueDate, old.createdAt())));
    }

    @Transactional
    public Optional<Todo> toggle(long id) {
        if (repository != null) {
            return repository.findById(id).map(e -> {
                e.done = !e.done;
                return repository.save(e).toRecord();
            });
        }
        return Optional.ofNullable(store.computeIfPresent(id, (k, old) -> new Todo(id,
            old.title(), old.description(), !old.done(), old.priority(),
            old.dueDate(), old.createdAt())));
    }

    @Transactional
    public boolean delete(long id) {
        if (repository != null) {
            if (!repository.existsById(id)) return false;
            repository.deleteById(id);
            return true;
        }
        return store.remove(id) != null;
    }

    public Map<String, Long> stats() {
        List<Todo> todos = all();
        long done = todos.stream().filter(Todo::done).count();
        long overdue = todos.stream()
            .filter(x -> !x.done() && x.dueDate() != null
                         && x.dueDate().isBefore(LocalDate.now())).count();
        return Map.of("total", (long) todos.size(), "done", done,
                      "pending", todos.size() - done, "overdue", overdue);
    }
}
