package com.todo.todo.dto;

public record AuthResponse(
        String token,
        String name,
        String email
) {
}
