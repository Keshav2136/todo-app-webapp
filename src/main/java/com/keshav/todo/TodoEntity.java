package com.keshav.todo;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

/** JPA row for a todo. Default profile stores these in in-memory H2;
 *  the postgres profile stores them in PostgreSQL/Supabase (see README). */
@Entity
@Table(name = "todos")
public class TodoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 500)
    public String title;
    @Column(length = 2000)
    public String description;
    public boolean done;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    public TodoService.Priority priority;
    public LocalDate dueDate;
    @Column(nullable = false)
    public Instant createdAt;

    protected TodoEntity() {}
    public TodoEntity(String title, String description, TodoService.Priority priority,
                      LocalDate dueDate, Instant createdAt) {
        this.title = title; this.description = description; this.priority = priority;
        this.dueDate = dueDate; this.createdAt = createdAt;
    }
    TodoService.Todo toRecord() {
        return new TodoService.Todo(id, title, description, done, priority, dueDate, createdAt);
    }
}
