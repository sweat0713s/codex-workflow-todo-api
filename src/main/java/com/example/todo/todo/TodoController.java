package com.example.todo.todo;

import com.example.todo.todo.dto.TodoCreateRequest;
import com.example.todo.todo.dto.TodoResponse;
import com.example.todo.todo.dto.TodoUpdateRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final TodoService todos;

    public TodoController(TodoService todos) {
        this.todos = todos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse create(@Valid @RequestBody TodoCreateRequest request, Authentication authentication) {
        return todos.create((Long) authentication.getPrincipal(), request);
    }

    @GetMapping
    public List<TodoResponse> list(Authentication authentication) {
        return todos.list((Long) authentication.getPrincipal());
    }

    @GetMapping("/search")
    public List<TodoResponse> search(@RequestParam(name = "keyword", required = false) String keyword,
            Authentication authentication) {
        return todos.search((Long) authentication.getPrincipal(), keyword);
    }

    @GetMapping("/{id}")
    public TodoResponse get(@PathVariable Long id, Authentication authentication) {
        return todos.get((Long) authentication.getPrincipal(), id);
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable Long id, @Valid @RequestBody TodoUpdateRequest request,
            Authentication authentication) {
        return todos.update((Long) authentication.getPrincipal(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        todos.delete((Long) authentication.getPrincipal(), id);
    }
}
