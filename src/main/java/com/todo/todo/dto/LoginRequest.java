package com.todo.todo.dto;

public record LoginRequest(
        String email,
        String password
) {
}
