package com.example.todo.todo;

import com.example.todo.common.exception.InvalidCredentialsException;
import com.example.todo.common.exception.TodoNotFoundException;
import com.example.todo.todo.dto.TodoCreateRequest;
import com.example.todo.todo.dto.TodoResponse;
import com.example.todo.todo.dto.TodoUpdateRequest;
import com.example.todo.user.User;
import com.example.todo.user.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoService {

    private final TodoRepository todos;
    private final UserRepository users;

    public TodoService(TodoRepository todos, UserRepository users) {
        this.todos = todos;
        this.users = users;
    }

    @Transactional
    public TodoResponse create(Long authenticatedUserId, TodoCreateRequest request) {
        User owner = users.findById(authenticatedUserId).orElseThrow(InvalidCredentialsException::new);
        Todo saved = todos.save(new Todo(request.title(), owner));
        return new TodoResponse(saved.getId(), saved.getTitle());
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> list(Long authenticatedUserId) {
        return todos.findByUser_IdOrderByIdAsc(authenticatedUserId).stream()
                .map(todo -> new TodoResponse(todo.getId(), todo.getTitle()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> search(Long authenticatedUserId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("검색어를 입력해 주세요.");
        }
        String normalizedKeyword = keyword.strip();
        return todos.searchByOwnerAndTitle(authenticatedUserId, normalizedKeyword).stream()
                .map(todo -> new TodoResponse(todo.getId(), todo.getTitle()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse get(Long authenticatedUserId, Long todoId) {
        Todo todo = todos.findByIdAndUser_Id(todoId, authenticatedUserId)
                .orElseThrow(TodoNotFoundException::new);
        return new TodoResponse(todo.getId(), todo.getTitle());
    }

    @Transactional
    public TodoResponse update(Long authenticatedUserId, Long todoId, TodoUpdateRequest request) {
        Todo todo = todos.findByIdAndUser_Id(todoId, authenticatedUserId)
                .orElseThrow(TodoNotFoundException::new);
        todo.updateTitle(request.title());
        return new TodoResponse(todo.getId(), todo.getTitle());
    }

    @Transactional
    public void delete(Long authenticatedUserId, Long todoId) {
        Todo todo = todos.findByIdAndUser_Id(todoId, authenticatedUserId)
                .orElseThrow(TodoNotFoundException::new);
        todos.delete(todo);
    }
}
