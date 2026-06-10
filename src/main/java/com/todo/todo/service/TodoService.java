package com.todo.todo.service;

import com.todo.todo.dto.TodoRequest;
import com.todo.todo.model.Todo;
import com.todo.todo.model.User;
import com.todo.todo.repository.TodoRepository;
import com.todo.todo.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final SecurityUtils securityUtils;

    public TodoService(TodoRepository todoRepository, SecurityUtils securityUtils) {
        this.todoRepository = todoRepository;
        this.securityUtils = securityUtils;
    }

    public List<Todo> findAll() {
        User user = securityUtils.getCurrentUser();
        return todoRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    public Todo findById(Long id) {
        return getOwnedTodo(id);
    }

    public Todo create(TodoRequest request) {
        validateTitle(request.title());
        User user = securityUtils.getCurrentUser();

        Todo todo = Todo.builder()
                .title(request.title().trim())
                .description(trimOrNull(request.description()))
                .completed(request.completed() != null && request.completed())
                .user(user)
                .build();

        return todoRepository.save(todo);
    }

    public Todo update(Long id, TodoRequest request) {
        Todo todo = getOwnedTodo(id);

        if (request.title() != null) {
            validateTitle(request.title());
            todo.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            todo.setDescription(trimOrNull(request.description()));
        }
        if (request.completed() != null) {
            todo.setCompleted(request.completed());
        }

        return todoRepository.save(todo);
    }

    public Todo toggleCompleted(Long id) {
        Todo todo = getOwnedTodo(id);
        todo.setCompleted(!todo.isCompleted());
        return todoRepository.save(todo);
    }

    public void delete(Long id) {
        if (!todoRepository.existsByIdAndUserId(id, securityUtils.getCurrentUser().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
        todoRepository.deleteById(id);
    }

    private Todo getOwnedTodo(Long id) {
        User user = securityUtils.getCurrentUser();
        return todoRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found"));
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
