package com.keshav.todo;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

/** Server-rendered web UI (Thymeleaf) over the same TodoService as the REST API. */
@Controller
public class WebController {
    private final TodoService service;
    public WebController(TodoService service) { this.service = service; }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Boolean done,
                       @RequestParam(required = false) TodoService.Priority priority, Model model) {
        model.addAttribute("todos", service.list(done, priority, q));
        model.addAttribute("stats", service.stats());
        model.addAttribute("priorities", TodoService.Priority.values());
        model.addAttribute("q", q); model.addAttribute("done", done); model.addAttribute("priority", priority);
        return "index";
    }

    @PostMapping("/todos")
    public String create(@RequestParam String title,
                         @RequestParam(required = false) String description,
                         @RequestParam(required = false) TodoService.Priority priority,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                         RedirectAttributes flash) {
        if (title == null || title.isBlank()) { flash.addFlashAttribute("error", "Title is required."); return "redirect:/"; }
        service.create(title, description, priority, dueDate);
        flash.addFlashAttribute("message", "Todo added.");
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/toggle")
    public String toggle(@PathVariable long id) { service.toggle(id); return "redirect:/"; }

    @PostMapping("/todos/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes flash) {
        boolean removed = service.delete(id);
        flash.addFlashAttribute(removed ? "message" : "error", removed ? "Todo deleted." : "Todo not found.");
        return "redirect:/";
    }
}
