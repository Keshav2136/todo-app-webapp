package com.keshav.todo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/todos")
public class TodoController {
    private final TodoService service;
    public TodoController(TodoService service) { this.service = service; }

    public record CreateRequest(@NotBlank String title, String description,
        TodoService.Priority priority,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {}
    public record UpdateRequest(String title, String description, Boolean done,
        TodoService.Priority priority,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {}

    @PostMapping
    public ResponseEntity<TodoService.Todo> create(@Valid @RequestBody CreateRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(r.title(), r.description(), r.priority(), r.dueDate()));
    }
    @GetMapping
    public List<TodoService.Todo> list(@RequestParam(required = false) Boolean done,
            @RequestParam(required = false) TodoService.Priority priority,
            @RequestParam(required = false) String q) {
        return service.list(done, priority, q);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        return service.get(id).map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable long id, @RequestBody UpdateRequest r) {
        return service.update(id, r.title(), r.description(), r.done(), r.priority(), r.dueDate())
            .map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<?> toggle(@PathVariable long id) {
        return service.toggle(id).map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable long id) {
        return service.delete(id) ? ResponseEntity.noContent().build()
                                   : ResponseEntity.notFound().build();
    }
    @GetMapping("/stats")
    public Map<String, Long> stats() { return service.stats(); }
}
